package edu.upc.dsa.elgolpe.models;

/**
 * Una denúncia d'abús (segon mínim). Mateixos camps que IssueTO del servidor:
 * POST /issue { date, title, message, sender }. Serveix per enviar-la i per rebre la llista.
 */
public class Issue {
    private String date;
    private String title;
    private String message;
    private String sender;

    public Issue(String date, String title, String message, String sender) {
        this.date = date;
        this.title = title;
        this.message = message;
        this.sender = sender;
    }

    public String getDate() {
        return date;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getSender() {
        return sender;
    }
}
