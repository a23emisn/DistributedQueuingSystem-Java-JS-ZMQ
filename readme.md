# Heterogenous Distributed Queuing System

## Created by

- Matthew Shamounnia & Emil Snäckerström

## Programming Languages and Versions used:

- `studentclient` and `supervisorclient` implemented using **Java** with a **Swing** GUI. 
- `server` implemented using **Javascript**,  with **Node.js** as the runtime environment.
- **ZeroMQ**

## Configuration and execution overview of the application

### 1. Installing required dependencies
Before running the application some required dependencies are needed.

#### Node.js (server)
Firstly, make sure node.js is installed on your machine.

When node.js is installed, run the following command in the command line interface to install the npm package manager for Javascript, if not already included with node.js:

"npm install zeromq" 

(Necessary bindings for node.js).

#### Java (Client side)
In your IDE, make sure Java 17 is used and extensions for Maven are installed. 

The pom.xml file for both `supervisorclient` and `studentclient` includes dependencies needed for runnning the application.
These will be fetched when building the application.

jeromq-0.5.2.jar (ZMQ bindings for Java).

gson-2.10.1.jar (Gson: Java/JSON serialization).

### 2. Running the server

Navigate to the `DistributedQueuingSystem\server` folder in the command line, and run the server with the command: node Server.js. 
The reply socket is initialized on port 5556 used for responses and publisher socket on port 5555 for broadcasting.

### 3. Running student and supervisor clients

Run the program in your IDE. 
For a studentclient, run: `DistributedQueuingSystem\studentclient\src\main\java\group\Main.java`.
For a supervisorclient, run: `DistributedQueuingSystem\supervisorclient\src\main\java\group\Main.java`. 

You will be asked for the following:
Server address (default: localhost)
Listening port (default: 5555)
Reply port (default: 5556)

Click connect and you will enter the client.

Note: The defaults are for connecting to a local server.

#### In the student interface, you can:
- Enter the queue with your name.
- View the current queue positions.
- Receive supervisor notifications.
- Click "Leave queue" to exit the queue.
- Rejoin the queue automatically if server briefly disconnects. 

#### In the supervisor inferface, you can:
- Connect as a supervisor with a name.
- View queuing students.
- Supervise students when, and send them notification messages.
- Automatic status updates (Available/Occupied) based on status.

## Tinyqueue API

The system uses JSON messages over ZeroMQ (REQ/REP and PUB/SUB) for the interactions between studentclient/supervisor client and server.
Below are the requests/response JSON used in the API including our extensions.

#### Queue status
Sent to all clients in response to new subscribers or changes in the queue, for example new clients entering the queue or students receiving supervision. The queue status is an ordered array of Queue tickets, where the first element represent the first student in the queue.

Sent by: server Topic: queue

[ 
    {"ticket": index, "name": "name"}
]

#### Supervisor status
Sent to all clients in response to new subscribers or changes in the list of supervisors, for example new supervisors connecting or when the status of a supervisor changes.

Sent by: server Topic: supervisors

[ 
    {"name": name, "status": "pending"|"available"|"occupied", "client": undefined|{"ticket":index,"name":"name"}}
]

#### User Messages
The server will also publish messages directly to individual users (students). These messages are received by all clients representing that user. These messages may for example indicate that it's the user's turn to receive supervision.

Sent by: server Topic: name of user

{
    "supervisor":"name of supervisor",
    "message":"message from supervisor"
}

#### Enter queue
Indicates that a user with specified name want to enter the queue.

A single user may connect through several clients. If another client with the same name is already connected, both clients hold the same place in the queue. Sent by: client. Expected response from server: Queue ticket.

{
    "clientId": "unique id string",
    "name": "name",
    "enterQueue": true
}

#### Queue ticket
Indicates that the client with specified name and ticket has entered the queue. Sent by: server.

{
    "name": "name",
    "ticket": "index"
}

#### Message request
The server accepts message requests from supervisor clients. A message request results in a User message being sent to listening clients. For test purposes, student clients can send messages to themselves, simulating the presence of a supervisor. Sent by: client.

{
    "clientId": "unique id string",
    "name": "name",
    "message": {"recipient": "name", "body": "message content"}
}

#### Heartbeat 
All clients are expected to send a regular messages (heartbeats) to indicate that they want to maintain their plaice in the queue. Clients with a heartbeat interval larger than 4 seconds will be considered inactive, and will be removed from queue. Sent by: client. Expected response from server: {}.

{
    "clientId": "unique id string"
}

#### Error message
Sent in response to any client message that does not follow the specified API. The server may also use this message type to indicate other types of errors, for example invalid name strings. Sent by: server.

{
    "error": "error type",
    "msg": "error description"
}

#### Enter supervising list
Sent by client when entering as a supervisor.

{
    "clientId": "unique id string",
    "name": "name of supervisor",
    "type" : "supervisor",
    "status": "pending"|"available"|"occupied",
    "student": "undefined|{"ticket":index,"name":"name"}"
}

#### Attending a student 
Sent by client when attending a student.

{
    "clientId": "unique id string",
    "name": "name of supervisor",
    "type": "cancel",
    "student": "name of student"
}

#### Cancel attending a student
Sent by client when cancelling the supervision/attending a student.

{
    "type": "cancel",
    "name": "name of supervisor"
}


