package nodes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonDeserializer;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import protocols.HTTP;
import protocols.MQTT;
import protocols.Protocol;

public class NetworkModel {
    //This will be the name of the model
    private final String name;
    private List<Room> rooms;
    public NetworkModel(String n){
        this.name = n;
        rooms = new ArrayList<>();
    }
    public void addRoom(Room room){
        rooms.add(room);
    }
    public void removeRoom(Room room){
        rooms.remove(room);    
    }
    public String getName(){
        return name;
    }
    public List<Room> getRooms(){
        return rooms;
    }
    //
    private static Gson createGson() {
        JsonDeserializer<NetworkNode> nodeDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();
            String type = obj.get("nodeType").getAsString();
            return switch (type) {
                case "ServerNode" -> context.deserialize(json, ServerNode.class);
                case "ClientNode" -> context.deserialize(json, ClientNode.class);
                case "CleverNode" -> context.deserialize(json, CleverNode.class);
                default -> throw new JsonParseException("Unknown nodeType: " + type);
            };
        };

        JsonDeserializer<Protocol> protocolDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();
            String type = obj.get("name").getAsString();
            return switch (type) {
                case "HTTP" -> context.deserialize(json, HTTP.class);
                case "MQTT" -> context.deserialize(json, MQTT.class);
                default -> throw new JsonParseException("Unknown protocolType: " + type);
            };
        };

        return new GsonBuilder()
                .registerTypeAdapter(NetworkNode.class, nodeDeserializer)
                .registerTypeAdapter(Protocol.class, protocolDeserializer)
                .setPrettyPrinting()
                .create();
    }

    // SAVE
    public void modelSave(String filename) throws IOException {
        // We prepare the nodes
        for (Room r : rooms) {
            for (NetworkNode n : r.getNodes()) { // (Ehhez tegyél egy getNodes() gettert a Room-ba!)
                n.prepareForSave();
            }
        }
        // Then we write the datas to the file
        try (FileWriter writer = new FileWriter(filename)) {
            createGson().toJson(this, writer);
        }
    }

    // LOAD
    public static NetworkModel modelLoad(String filename) throws IOException {
        NetworkModel model;
        try (FileReader reader = new FileReader(filename)) {
            model = createGson().fromJson(reader, NetworkModel.class);
        }

        // We reset the connections in each room
        for (Room r : model.rooms) {
            Map<String, NetworkNode> ipMap = new HashMap<>();
            
            // First the init of transients nad get the ip-Node pairs
            for (NetworkNode n : r.getNodes()) {
                n.initAfterLoad();
                ipMap.put(n.getIp(), n);
            }

            // Then we add the connections and subscribes for MQTT broker
            for (NetworkNode n : r.getNodes()) {
                for (String targetIp : n.getConnectedIps()) {
                    NetworkNode target = ipMap.get(targetIp);
                    if (target != null) {
                        n.addConnection(target);
                    }
                }
                // Here we check whether the node is a sever and if is then we subscribes the
                // nodes to the broker
                if (n.isServer()) {
                    ServerNode server = (ServerNode) n;
                    for (Map.Entry<String, Set<String>> entry : server.getSavedBrokerIps().entrySet()) {
                        String topic = entry.getKey();
                        for (String subIp : entry.getValue()) {
                            NetworkNode subscriber = ipMap.get(subIp);
                            if (subscriber != null) {
                                server.suscribes(topic, subscriber);
                            }
                        }
                    }
                }
            }
        }
        return model;
    }
}
