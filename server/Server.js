const zmq = require("zeromq");
const fs = require("fs");

const STATE_FILE = "server_state.json";

async function run() {
  const rep = new zmq.Reply();
  await rep.bind("tcp://127.0.0.1:5556");

  const pub = new zmq.Publisher();
  await pub.bind("tcp://127.0.0.1:5555");

  console.log("Server started, waiting for clients.");

  var queue = new Map();       
  var supervisors = new Map();  
  var clients = new Map();     

  function saveState() {
    var state = { queue: [], supervisors: [] };

    queue.forEach(function (clientSet, name) { 
      if (clientSet.size > 0) { 
        state.queue.push({ 
          name: name, 
          clients: Array.from(clientSet)
        }); 
      }
    });

    supervisors.forEach(function (sup, name) { 
      state.supervisors.push({ 
        name: name, 
        status: sup.status, 
        client: sup.client, 
        lastActive: sup.lastActive 
      }); 
    });

    fs.writeFileSync(STATE_FILE, JSON.stringify(state, null, 2));
    console.log("State saved.");
  }

  function findNameByClientId(id) {
    var result = null;
    queue.forEach(function (setIds, nm) { 
      if (setIds.has(id)) { 
        result = nm; 
      } 
    });
    return result;
  }

  function fakedClientsFromQueue() {
    var fakeLastSeen = Date.now() - 10000; 
    queue.forEach(function (setIds, nm) { 
      setIds.forEach(function (cid) { 
        if (!clients.has(cid)) { 
          clients.set(cid, { 
            name: nm, 
            type: "student", 
            lastSeen: fakeLastSeen 
          }); 
        } 
      }); 
    });
  }

  function loadState() {
    if (fs.existsSync(STATE_FILE)) {
      var fromJson = fs.readFileSync(STATE_FILE);
      var state = JSON.parse(fromJson);

      queue = new Map();
      for (var i = 0; i < state.queue.length; i++) {
        var entry = state.queue[i];
        queue.set(entry.name, new Set(entry.clients)); 
      }

      supervisors = new Map();
      for (var j = 0; j < state.supervisors.length; j++) {
        var supEntry = state.supervisors[j];
        supervisors.set(supEntry.name, { status: supEntry.status || "available", client: supEntry.client || null, lastActive: null });
      }

      clients.clear();
      fakedClientsFromQueue();

      console.log("State loaded from file.");
      publishData(); 
    }
  }

  loadState();

  function publishData() {
    var studentNames = Array.from(queue.keys());
    var studentData = [];
    for (var i = 0; i < studentNames.length; i++) {
      studentData.push({ name: studentNames[i], ticket: i + 1 });
    }

    pub.send(["queue", JSON.stringify(studentData)]);
    console.log("Published queue:", studentData);

    var supervisorData = [];
    supervisors.forEach(function (sup, name) {
      supervisorData.push({ name: name, status: sup.status, client: sup.client });
    });

    pub.send(["supervisors", JSON.stringify(supervisorData)]);
    console.log("Published supervisor list:", supervisorData);
  }

  setInterval(function () {
    var now = Date.now();
    var changed = false;

    var dataToSave = Array.from(clients.entries());
    for (var i = 0; i < dataToSave.length; i++) {
      var id = dataToSave[i][0];
      var info = dataToSave[i][1];

      if (now - info.lastSeen > 4000) {
        console.log("Client:", id, "timed out.", info.type + ":", info.name, "left.");
        clients.delete(id);

        if (info.type === "student") {
          var setForStudent = queue.get(info.name);
          if (setForStudent) {
            setForStudent.delete(id);
            if (setForStudent.size === 0) {
              queue.delete(info.name);
            }
          }
        } else if (info.type === "supervisor") {
          supervisors.delete(info.name);
        }

        changed = true;
      }
    }

    supervisors.forEach(function (sup, name) {
      if (sup.status === "available" && sup.lastActive && now - sup.lastActive > 60000) {
        sup.status = "pending";
        supervisors.set(name, sup);
        console.log(name, "idle for >60s, status set to pending.");
        changed = true;
      }
    });

    if (changed) {
      saveState();
      publishData();
    }
  }, 1000);

  for await (const [msg] of rep) {
    var text = msg.toString();
    var reply = {};

    publishData();

    try {
      var data = JSON.parse(text);

      var clientId = data.clientId;
      var name = data.name;
      var enterQueue = data.enterQueue;
      var status = data.status;
      var type = data.type;
      var student = data.student;
      var message = data.message;

      var prev = clients.get(clientId);
      var useName = name || (prev && prev.name);
      if (!useName) {
        var guessed = findNameByClientId(clientId);
        if (guessed) {
          useName = guessed;
        }
      }

      var useType = (prev && prev.type) || null;

      clients.set(clientId, {
        name: useName,
        type: useType,
        lastSeen: Date.now()
      });

      if (enterQueue && name) {
        if (!queue.has(name)) {
          queue.set(name, new Set());
          console.log("Student added:", name);
        } else {
          console.log("Student:", name, "is already in queue! New clientId added.");
        }

        queue.get(name).add(clientId);
        clients.set(clientId, { name: name, type: "student", lastSeen: Date.now() });

        saveState();
        publishData();

        var studentNames = Array.from(queue.keys());
        reply = { ticket: studentNames.indexOf(name) + 1, name: name };
      }

      else if (type === "supervisor" && name) {
        if (!supervisors.has(name)) {
          supervisors.set(name, {
            status: status || "available",
            clientId: clientId,
            client: student ? { name: student } : null
          });
          console.log("Supervisor added:", name + ".", "Status set to:", status + ".");
        } else {
          console.log("Supervisor:", name, "is already in supervising!");
        }
        clients.set(clientId, { name: name, type: "supervisor", lastSeen: Date.now() });

        saveState();
        publishData();

        reply = { name: name, status: status || "available" };
      }

      else if (type === "attend") {
        if (queue.has(student)) {
          var names = Array.from(queue.keys());
          var ticketNum = names.indexOf(student) + 1;

          queue.delete(student);

          var sup = supervisors.get(name);
          if (sup) {
            sup.status = "occupied";
            console.log("Supervisor:", name, "now attends:", student + ".", "Status set to occupied.");
            sup.client = { name: student, ticket: ticketNum };
            sup.lastActive = Date.now();
            supervisors.set(name, sup);
          }

          saveState();
          publishData();

          reply = { action: "attend", student: student };
        } else {
          reply = { error: "not_in_queue", msg: "Student not found in queue" };
        }
      }

      else if (type === "cancel") {
        if (supervisors.has(name)) {
          var sup2 = supervisors.get(name);
          var attendedStudent = sup2 && sup2.client;

          if (attendedStudent && attendedStudent.name) {
            pub.send([ attendedStudent.name, JSON.stringify({ supervisor: name, message: "finished" }) ]);
          }

          sup2.status = "available";
          console.log("Supervisor:", name, "finished supervising:", attendedStudent && attendedStudent.name, ". Status set to available.");
          sup2.client = null;
          sup2.lastActive = Date.now();
          supervisors.set(name, sup2);

          saveState();
          publishData();

          reply = { action: "cancel" };
        } else {
          reply = { error: "supervisor_not_found", msg: "Supervisor not found" };
        }
      }

      else if (message && message.recipient && message.body) {
        var recipient = message.recipient;
        console.log("Routing message from", name, "to", recipient, ":", message.body);

        pub.send([ recipient, JSON.stringify({ supervisor: name, message: message.body }) ]);
        reply = { action: "message", to: recipient };
      }

      else {
        var receiver= clients.get(clientId);
        if (receiver&& !receiver.name) {
          var guess = findNameByClientId(clientId);
          if (guess) {
            clients.set(clientId, { name: guess, type: "student", lastSeen: Date.now() });
          }
        }
        console.log("Heartbeat from:", clientId);
        reply = {};
      }

    } catch (err) {
      reply = { error: "invalid_request", msg: err.message };
    }

    await rep.send(JSON.stringify(reply));
  }
}

run();
