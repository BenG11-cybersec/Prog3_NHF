# Clever Home — Smart Home Network Simulator

**Clever Home** is a Java Swing desktop application for designing, visualizing, and simulating smart-home IoT networks. It models multi-room network topologies with servers, user clients, and smart devices, supporting encrypted **HTTP** messaging, topic-based **MQTT** broadcasting, real-time packet animations, and **JSON** persistence.

---

## How It Works

The simulator organizes networks into a three-level hierarchy: **Network Model → Rooms → Devices**.

* **Server (`ServerNode`):** Routes HTTP traffic between connected devices and acts as an MQTT broker managing topics and subscribers. Each server has a configurable connection capacity.
* **Client (`ClientNode`):** Represents a user endpoint (e.g., phone, laptop) that can support HTTP, MQTT, or both protocols.
* **Smart Device (`CleverNode`):** Represents an IoT appliance or sensor (e.g., lamp, thermostat) operating on a single protocol (HTTP or MQTT) and storing its latest received state.

### Communication & Visual Feedback
* **HTTP (Point-to-Point & Encrypted):** Every device has a unique private key and `Cipher`. Outgoing HTTP messages are encrypted using the target device's cipher and decrypted upon arrival.
* **MQTT (Publish / Subscribe):** Smart devices register MQTT topics on connected servers. Clients supporting MQTT can subscribe to these topics and receive broadcasts simultaneously.
* **Interactive Canvas (`NetworkCanvas`):** Displays nodes, connections, and pulsing online/offline status indicators. When a message is sent, an animated red dot travels from the sender to the server, then onward to the recipient(s), while every step is recorded in the simulation log.

---

## Tutorial: How to Use the Application

### 1. Create a Network Model and Room
1. Open **File → New Model** and enter a name (e.g., `HomeNetwork`).
2. Select the model in the left project tree, click **New Room**, and enter a room name (e.g., `LivingRoom`).

### 2. Add Devices
1. Select a room in the tree and click **New Device**.
2. First, add a **ServerNode**: provide a name, unique IP address (e.g., `192.168.1.1`), and maximum capacity (minimum 5).
3. Add a **CleverNode** or **ClientNode**:
   * Enter a name and unique IP (duplicate IPs within a model are blocked).
   * Select one or more servers from the list to connect to.
   * Choose the protocol (**HTTP**, **MQTT**, or **Both** for clients).
   * *Tip:* When creating an MQTT `CleverNode`, you can immediately register up to 3 MQTT topics in the dialog.
4. The device by default is online(active), that you can see from the pulsing green dots on the device image on the canvas. The user is able to deactivate(offline) the device(the process for this is defined in the next(3.) paragraph).

### 3. Arrange, Inspect, and Edit Connections
* **Move devices:** Drag and drop any icon on the canvas to reposition it.
* **Inspect details:** **Double-click** any node on the canvas to view its IP, status, protocols, server capacity usage, or active MQTT topics and subscribers. Under these infos there will be two buttons: pressing **Activate** sets the device status online, pressing **Deactivate** sets the device status offline.
* **Modify links:** Select a client or smart device and use **Add Connection** or **Remove Connection** to link/unlink servers.
* **Delete items:** Use **Remove Device**, **Remove Room**, or **Remove Model** to clean up (the last server in a room cannot be deleted while devices depend on it).

### 4. Send Messages (HTTP & MQTT)
* **For MQTT:** First select an MQTT-capable `ClientNode`, click **Subscribe**, and choose which available topics to listen to.
* **Send a message:**
  1. Select a `ClientNode` or `CleverNode` (from the tree or by clicking it on the canvas).
  2. Click **Send Message**.
  3. Enter your message, pick the protocol (for clients), select the routing server(s), and choose the target device(s) or MQTT topic(s). The program will dinamically offer the devices or topics that are available to send message to based on the protocol(s) and server(s) you have choosen.
  4. Click **OK** to watch the red packet animate across the links and read the delivery trace in the bottom log panel.
  5. If one of the choosen devices or one of the devices that is connected to the choosen topics is offline(deactivate), then a warning message will pop up telling the user that sending to that device is not possible. Click **OK** to this warning and the process will continue.
  6. *Note: Only an activated(online) device can send message!*

### 6. Save and Load Networks
* Use **File → Save (JSON)...** to export all models, room layouts, node coordinates, connections, and MQTT subscriptions into a JSON file. After clicking to save your project a window will pop up to write in the desired name of the file(without file extension) you want to save into.
* Use **File → Load (JSON)...** to restore a previously saved workspace. After clicking you need to add the name of the file(without file extension) you want to load from a project

---

## Project Structure

* `frames` — UI and control layer (`MainFrame`, `NetworkCanvas`, `NetworkController`, `ActionTreeNode`)
* `nodes` — Core network model and Gson serialization (`NetworkModel`, `Room`, `NetworkNode`, `ServerNode`, `ClientNode`, `CleverNode`)
* `protocols` — Communication protocol implementations (`Protocol`, `HTTP`, `MQTT`)
* `support` — Encryption (`Cipher`), message packets (`Package`), and coordinates (`Position`)
* `exceptions` — Custom runtime validation exceptions (`InvalidProtocol`, `NetworkNodeNotExists`, `TopicDoesNotExists`, `UnAuthorizedNode`)

---

## Build, Run & Test

**Requirements:** Java JDK 17+ and Apache Maven.

```bash
# Clone the repository
git clone https://github.com/BenG11-cybersec/Prog3_NHF.git
cd Prog3_NHF

# Run the JUnit 5 test suite
mvn test

# Compile and start the application
mvn compile exec:java -Dexec.mainClass="frames.MainFrame"
```

*(You can also run `frames.MainFrame` directly from IntelliJ IDEA or VS Code.)*
