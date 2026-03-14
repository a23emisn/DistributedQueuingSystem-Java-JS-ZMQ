package group;

public class Student {
  String name;
  int ticket;
  boolean underSupervision;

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

  public boolean setUnderSupervision(boolean underSupervision) {
    return this.underSupervision = underSupervision;
  }

  public boolean getUnderSupervision() {
    return this.underSupervision;
  }
}


