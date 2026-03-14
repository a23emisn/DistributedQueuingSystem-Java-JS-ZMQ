package group;

public class Supervisor {
  String name;
  String status;
  Student client;

  public Supervisor() {}

  @Override
  public String toString() {
    if (client == null) {
      return name + ": " + status;
    } else {
      return name + ": " + status + ". Currently helping: " +
        client.getName();
    }
  }

  public String getName() {
    return name;
  }

  public String getStatus() {
    return status;
  }

  public Student getClient() {
    return client;
  }

  public void setName(String n) {
    name = n;
  }

  public void setStatus(String s) {
    status = s;
  }

  public void setClient(Student c) {
    client = c;
  }
}