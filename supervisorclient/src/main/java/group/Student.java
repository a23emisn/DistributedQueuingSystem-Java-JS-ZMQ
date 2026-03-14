package group;

public class Student {
  String name;
  int ticket;

  public Student() {}

  @Override
  public String toString() {
    return ticket + ". " + name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setTicket(int t) {
    this.ticket = t;
  }

  public String getName() {
    return this.name;
  }

  public int getTicket() {
    return this.ticket;
  }
}
