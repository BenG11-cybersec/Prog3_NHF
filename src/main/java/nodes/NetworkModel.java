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
    @Override
    public String toString(){
        return name;
    }
    public Boolean Ipcheck(String ip){
        for(Room room : rooms){
            if(room.IPcheck(ip)) return true;
        }
        return false;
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

    // Prepare for Save
    public void prepare() {
        for (Room r : rooms) {
            for (NetworkNode n : r.getNodes()) {
                n.prepareForSave();
            }
        }
    }

    // One model set up after load
    public void restore() {
        if (rooms == null) {
            rooms = new ArrayList<>();
            return;
        }
        Map<String, NetworkNode> ipMap = new HashMap<>();

        for (Room r : rooms) {
            for (NetworkNode n : r.getNodes()) {
                n.initAfterLoad();
                ipMap.put(n.getIp(), n);
            }
        }

        for (Room r : rooms) {
            for (NetworkNode n : r.getNodes()) {
                for (String targetIp : n.getConnectedIps()) {
                    NetworkNode target = ipMap.get(targetIp);
                    if (target != null) {
                        n.addConnection(target);
                    }
                }
                if (n.isServer()) {
                    ServerNode server = (ServerNode) n;
                    if (server.getSavedBrokerIps() != null) {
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
        }
    }

    // Saves all of the models are in NetworkController
    public static void saveAll(List<NetworkModel> models, String filename) throws IOException {
        for (NetworkModel m : models) {
            m.prepare();
        }
        try (FileWriter writer = new FileWriter(filename)) {
            createGson().toJson(models, writer);
        }
    }

    // Loads all of the models form the given file
    public static List<NetworkModel> loadAll(String filename) throws IOException {
        List<NetworkModel> loadedModels;
        try (FileReader reader = new FileReader(filename)) {
            java.lang.reflect.Type setType = new com.google.gson.reflect.TypeToken<List<NetworkModel>>(){}.getType();
            loadedModels = createGson().fromJson(reader, setType);
        }
        if (loadedModels == null) {
            return new java.util.ArrayList<>();
        }
        for (NetworkModel m : loadedModels) {
            m.restore();
        }
        return loadedModels;
    }
    public NetworkNode findNode(String str){
        for(Room room : rooms){
            NetworkNode nn = room .findNode(str);
            if(nn != null) return nn;
        }
        return null;
    }
}
