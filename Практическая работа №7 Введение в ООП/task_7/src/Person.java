import java.io.Serializable;

abstract class Person implements Serializable {
    protected String id;
    protected String username;
    protected String password;

    public Person(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }

    @Override
    public  String toString(){
        return String.format("%s: %s",getRole(), username);
    }
}