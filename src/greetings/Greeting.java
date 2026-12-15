package greetings;

public class Greeting {

    private Person person;
    private int hour;
    private String moment;
    private String text;

    public Greeting(Person person, int hour) {
        this.person = person;
        this.hour = hour;
    }

    public Person getPerson() {
        return person;
    }

    public int getHour() {
        return hour;
    }

    public String getMoment() {
        return moment;
    }

    public void setMoment(String moment) {
        this.moment = moment;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
