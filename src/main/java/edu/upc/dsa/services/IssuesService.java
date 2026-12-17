package edu.upc.dsa.services;

import edu.upc.dsa.dto.IssueTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.log4j.Logger;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * Denuncias de abusos (segundo minimo). Rutas "dummy": no usan la base de datos.
 * - POST /issue: recibe la denuncia y la escribe en la consola.
 * - GET /issue: devuelve unas denuncias de ejemplo mas las que se han enviado desde que arranco el servidor.
 * Las enviadas se guardan solo en memoria: al parar el servidor se pierden.
 */
@Api(value = "/elgolpe/issue", description = "Denuncias de abusos (rutas dummy, sin base de datos)")
@Path("/elgolpe/issue")
public class IssuesService {
    final static Logger logger = Logger.getLogger(IssuesService.class);

    // static: Jersey crea un IssuesService nuevo en cada peticion, asi la lista se comparte entre todas
    private static final List<IssueTO> issues = new ArrayList<>();

    static {
        issues.add(new IssueTO("2026-12-10", "Lenguaje ofensivo", "Un usuario insulta a otros jugadores en el ranking.", "vera"));
        issues.add(new IssueTO("2026-12-12", "Nombre inapropiado", "Hay un usuario con un nombre ofensivo.", "nico"));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Enviar una denuncia (se escribe en la consola del servidor)")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Denuncia recibida", response = IssueTO.class),
            @ApiResponse(code = 400, message = "Falta el titulo, el mensaje o quien la envia")
    })
    public Response enviar(IssueTO issue) {
        if (issue == null || vacio(issue.getTitle()) || vacio(issue.getMessage()) || vacio(issue.getSender())) {
            logger.error("denuncia incompleta: " + issue);
            return Response.status(400).build();
        }
        // si el cliente no envia la fecha, se pone la de hoy
        if (vacio(issue.getDate())) issue.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

        logger.info("DENUNCIA RECIBIDA: " + issue);
        synchronized (issues) {
            issues.add(issue);
        }
        return Response.status(201).entity(issue).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Listar las denuncias (la mas reciente primero)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de denuncias", response = IssueTO.class, responseContainer = "List")
    })
    public Response listar() {
        List<IssueTO> lista;
        synchronized (issues) {
            lista = new ArrayList<>(issues);
        }
        // la ultima que ha llegado, primero
        Collections.reverse(lista);
        logger.info("listar denuncias: " + lista.size());
        GenericEntity<List<IssueTO>> entity = new GenericEntity<List<IssueTO>>(lista) {};
        return Response.status(200).entity(entity).build();
    }

    private boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
