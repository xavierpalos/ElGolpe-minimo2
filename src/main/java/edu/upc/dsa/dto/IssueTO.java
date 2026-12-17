package edu.upc.dsa.dto;

/**
 * Denuncia de un abuso (segundo minimo). Los nombres de los campos son los del enunciado:
 * POST /issue { date, title, message, sender }.
 */
public class IssueTO {
    private String date;
    private String title;
    private String message;
    private String sender;

    public IssueTO() {
    }

    public IssueTO(String date, String title, String message, String sender) {
        this.date = date;
        this.title = title;
        this.message = message;
        this.sender = sender;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    @Override
    public String toString() {
        return "Issue{date='" + date + "', title='" + title + "', message='" + message + "', sender='" + sender + "'}";
    }
}
