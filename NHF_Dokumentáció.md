# Dokumentáció
## Horváth Benedek Sámuel - EQ6ONB

## Osztálydiagram
![osztálydiagram](src/main/resources/osztalydiagram.png)


---

## `frames` csomag

### `ActionTreeNode`
A bal oldali fa egy-egy kattintható sorát (modell, szoba vagy eszköz) valósítja meg.

**Attribútumok:**
* `onSelectAction`: Az a művelet, ami akkor fut le, amikor rákattintunk erre a sorra a fában.

**Metódusok:**
* `ActionTreeNode(Object userObject, Runnable onSelectAction)`: Létrehozza a fa elemet a kiírandó szöveggel és a kattintáshoz tartozó művelettel.
* `select()`: Lefuttatja a tárolt műveletet, ha meg lett adva.

---

### `MainFrame`
A program főablaka, ami összefogja a menüt, a felső gombsort, a bal oldali fát, a középső rajzfelületet és az alsó logot.

**Attribútumok:**
* `menuNew`, `menuSave`, `menuLoad`: A felső File menü menüpontjai új modell készítéséhez, mentéshez és betöltéshez.
* `btnAddRoom`, `btnAddDevice`, `btnSendMsg`, `btnSuscribe`: A felső eszköztár gombjai új szoba, új eszköz, üzenetküldés és MQTT feliratkozás indításához.
* `btnRemoveModel`, `btnRemoveRoom`, `btnRemoveDevice`: Törlésre szolgáló gombok modell, szoba és eszköz eltávolításához.
* `btnAddConnection`, `btnRemoveConnection`: Gombok meglévő eszközök szerverekhez való csatlakoztatásához és leválasztásához.
* `projectTree`: A bal oldali fa, ami kilistázza a modelleket, szobákat és eszközöket.
* `canvas`: A középső rajzfelület, ahol az eszközök és az őket összekötő vonalak látszanak.
* `logArea`: Az alsó szövegdoboz, ahová a program kiírja az eseményeket és az üzenetek útját.
* `controller`: A vezérlő, amin keresztül az ablak kezeli az adatokat.

**Metódusok:**
* `MainFrame()`: Beállítja az ablak méretét és címét, létrehozza a vezérlőt, majd felépíti a felületet és az eseménykezelőket.
* `initComponents()`: Létrehozza és elhelyezi az ablakban a menüt, a gombokat, a fát, a rajzvásznat és a naplódobozt.
* `initListeners()`: Megadja, hogy melyik gomb, menüpont vagy fa-elem kattintásakor mi történjen.
* `SendMessage()`: Felugró ablakot nyit az üzenet megírásához és a célpont kiválasztásához, majd elküldi az üzenetet és elindítja a mozgó piros pontot.
* `updateNextFieldBasedOnServers(List<ServerNode> list)`: Kigyűjti a kiválasztott szerverekről azokat az eszközöket, amelyekkel a küldő eszköz kommunikálni tud.
* `showAddDeviceDialog()`: Megnyitja az új eszköz hozzáadására szolgáló ablakot, ahol a név, IP, típus, protokoll, MQTT topicok és szerverkapacitás is megadható.
* `refreshTree()`: Frissíti és kinyitja a bal oldali fát, majd újrarajzolja a középső felületet.
* `appendLog(String message)`: Hozzáír egy új sort az alsó naplóhoz és az aljára görget.
* `main(String[] args)`: A program indítási pontja, ami megjeleníti a főablakot.

---

### `NetworkCanvas`
A középső rajzfelület, ami kirajzolja az eszközöket és a kapcsolatokat, kezeli az egérrel való mozgatást és az üzenetek animációját.

**Attribútumok:**
* `NODE_SIZE`, `NODE_RADIUS`: Az eszközök ikonjainak mérete és sugara pixelben.
* `PACKET_DURATION_MS`: Megadja ezredmásodpercben, mennyi idő alatt ér át a piros pont egyik eszköztől a másikig.
* `model`: Eltárolt hálózati modell arra az esetre, ha közvetlenül állítjuk be.
* `controller`: A vezérlő, ahonnan a vászon lekéri az aktuális modellt és a kijelölt elemeket.
* `frame`: A főablak, amihez a felugró információs ablak kapcsolódik.
* `serverIcon`, `clientIcon`, `cleverIcon`: A három eszköztípushoz betöltött képek.
* `draggedNode`, `dragOffsetX`, `dragOffsetY`: Az egérrel éppen húzott eszköz és a megfogási pont eltolása.
* `lastclicked`, `lastclickedtime`: Az utoljára megkattintott eszköz és a kattintás ideje, hogy a dupla kattintást fel lehessen ismerni.
* `activePackets`: A jelenleg úton lévő piros pont animációk listája.
* `animationTimer`: Időzítő, ami folyamatosan frissíti az animációkat és újrarajzolja a vásznat.

**Belső osztály: `PacketAnimation`**
Egyetlen, két eszköz között utazó piros pont adatait tárolja.
* `from`, `to`: A kiinduló és a cél eszköz.
* `startTime`, `durationMs`: Az indulás időpontja és az út hossza ezredmásodpercben.
* `onFinished`: Az a művelet, ami a pont beérkezése után lefut (például a következő ugrás elindítása).
* `PacketAnimation(...)`: Létrehozza a csomag animációt az indulási idő rögzítésével.
* `getProgress(long now)`: Kiszámolja 0 és 1 között, hogy az út hány százalékánál jár éppen a pont.

**Metódusok:**
* `NetworkCanvas(NetworkController ctr, JFrame f)`: Beállítja a vászon kinézetét, betölti a képeket, valamint elindítja az egérkezelést és az időzítőt.
* `initAnimationTimer()`: Létrehozza az időzítőt, ami lépteti az aktív pontokat, kiveszi a beérkezetteket és elindítja a hozzájuk tartozó folytatásokat.
* `animateMessage(NetworkNode from, NetworkNode to)`: Elindít egy piros pontot két összekötött eszköz között.
* `animateMessage(NetworkNode from, NetworkNode to, Runnable onFinished)`: Elindít egy piros pontot két eszköz között, és érkezéskor lefuttat egy plusz műveletet is.
* `loadIcons()`: Betölti a szerver, kliens és okoseszköz ikonjait a mappából.
* `loadImage(String resourcePath)`: Beolvas egy képfájlt a megadott helyről; ha nincs meg, üres értéket ad vissza.
* `initMouseListeners()`: Kezeli az eszközök kijelölését, áthúzását, dupla kattintáskor pedig egy ablakban kiírja az eszköz adatait.
* `setModel(NetworkModel model)`: Beállítja a megjelenítendő modellt és újrarajzolja a vásznat.
* `getActiveModel()`: Visszaadja az éppen megjelenítendő modellt.
* `getAllNodes(NetworkModel activeModel)`: Összegyűjti egy listába a modell összes szobájában lévő összes eszközt.
* `findNodeAt(int mouseX, int mouseY)`: Megkeresi, hogy az egérkattintás helyén van-e valamilyen eszköz.
* `paintComponent(Graphics g)`: Kirajzolja a vásznat: először a vonalakat, utána a mozgó pontokat, végül az eszközöket és a felirataikat.
* `drawConnections(Graphics2D g2d, List<NetworkNode> allNodes)`: Meghúzza a vonalakat az összekapcsolt eszközök között, a kijelölt eszköz vonalait kékkel kiemelve.
* `drawPackets(Graphics2D g2d, List<NetworkNode> allNodes)`: Kiszámolja az aktuális helyüket és kirajzolja az utazó piros pontokat.
* `drawNode(Graphics2D g2d, NetworkNode node, String roomName, boolean isSelectedRoom)`: Kirajzol egy eszközt a kijelölő keretével, az ikonjával és a felirataival.
* `getIconForNode(NetworkNode node)`: Visszaadja az eszköz típusához tartozó képet.
* `drawFallbackShape(Graphics2D g2d, NetworkNode node, int x, int y, int cx, int cy)`: Ha nem található a kép, egy színes kört és egy betűt rajzol az eszköz helyére.
* `drawNodeLabels(Graphics2D g2d, NetworkNode node, String roomName, int centerX, int startY)`: Kiírja az eszköz nevét, IP-címét és szobáját az ikon alá.

---

### `NetworkController`
A felület és az adatok közötti közvetítő osztály, ami nyilvántartja a modelleket és az éppen kijelölt elemeket.

**Attribútumok:**
* `models`: Az összes létrehozott vagy betöltött hálózati modell listája.
* `currentModel`: Az éppen kiválasztott modell.
* `selectedRoom`: Az éppen kiválasztott szoba.
* `selectedNode`: Az éppen kiválasztott eszköz.

**Metódusok:**
* `NetworkController()`: Létrehozza a vezérlőt egy üres modell-listával.
* `createNewModel(String modelName)`: Létrehoz egy új modellt, beteszi a listába és kijelöli aktívnak.
* `addRoom(String roomName)`: Hozzáad egy új szobát az aktív modellhez.
* `addServer(ServerNode node)`: Ellenőrzi, hogy nem foglalt-e az IP-cím, majd beteszi az új szervert a kiválasztott szobába.
* `addClientOrClever(NetworkNode node, List<ServerNode> server)`: Ellenőrzi az IP-címet, majd felveszi az új kliens vagy okoseszközt és összeköti a választott szerverekkel.
* `saveModels(String filename)`: Elmenti az összes modellt egy JSON fájlba.
* `loadModels(String filename)`: Betölti a modelleket egy megadott JSON fájlból.
* `sendClient(String mess, String to, String ser)`: Üzenetet küld a kiválasztott okoseszközről a megadott szerveren keresztül.
* `sendClever(String mess, String to, String ser, Protocol pr)`: Üzenetet küld a kiválasztott kliensről a kiválasztott protokollal.
* `formatProtocols(NetworkNode device)`: Szöveggé alakítja egy eszköz protokolljait a fában való megjelenítéshez.
* `buildTreeModel()`: Összeállítja a bal oldali fastruktúrát a modellekből, szobákból és eszközökből.
* `getCurrentModel()`, `getSelectedRoom()`, `getSelectedNode()`, `getModels()`: Visszaadják a kiválasztott modellt, szobát, eszközt vagy az összes modell listáját.
* `setSelectedNode(NetworkNode node)`, `setSelectedRoom(Room room)`, `setCurrentModel(NetworkModel nd)`: Beállítják az aktuális kijelölést, és a hozzá tartozó szobát meg modellt is frissítik.
* `removeModel()`: Törli az aktuálisan kijelölt modellt.
* `removeRoom()`: Törli a kijelölt szobát és bontja a benne lévő eszközök kapcsolatait.
* `removeDevice(JFrame frame)`: Törli a kijelölt eszközt, de nem engedi törölni egy szoba utolsó megmaradt szerverét.

---

## `nodes` csomag

### `NetworkModel`
Egy teljes hálózati modellt (házat) képvisel, összefogja a szobákat, és elvégzi a JSON fájlba mentést és visszatöltést.

**Attribútumok:**
* `name`: A modell neve.
* `rooms`: A modellhez tartozó szobák listája.

**Metódusok:**
* `NetworkModel(String n)`: Létrehoz egy új modellt a megadott névvel és üres szobalistával.
* `addRoom(Room room)`, `removeRoom(Room room)`: Hozzáad vagy töröl egy szobát a modellből.
* `getName()`, `getRooms()`, `toString()`: Visszaadják a modell nevét vagy a szobáinak listáját.
* `Ipcheck(String ip)`: Megvizsgálja, hogy a megadott IP-cím létezik-e már a modell valamelyik szobájában.
* `createGson()`: Beállítja a JSON olvasót/írót, hogy felismerje a különböző eszköz- és protokolltípusokat.
* `prepare()`: Mentés előtt minden eszközt felkészít a fájlba írásra.
* `restore()`: Betöltés után az elmentett IP-címek alapján újra összeköti az eszközöket és visszaállítja a szerverek MQTT feliratkozásait.
* `saveAll(List<NetworkModel> models, String filename)`: Elmenti az összes modellt a megadott nevű fájlba.
* `loadAll(String filename)`: Beolvassa a modelleket a fájlból és helyreállítja a kapcsolataikat.
* `findNode(String str)`: Megkeres egy eszközt a modellben az IP-címe alapján.

---

### `Room`
Egy szobát képvisel a modellen belül, ami a benne elhelyezett eszközöket tárolja.

**Attribútumok:**
* `name`: A szoba neve.
* `nodes`: A szobában lévő eszközök halmaza.

**Metódusok:**
* `Room(String n)`: Létrehoz egy üres szobát a megadott névvel.
* `addServer(NetworkNode n)`: Hozzáad egy szervert a szobához.
* `addClientOrClever(NetworkNode n, List<ServerNode> servers)`: Hozzáad egy kliens vagy okoseszközt a szobához, és összeköti a megadott szerverekkel.
* `removeNode(NetworkNode n)`: Eltávolít egy eszközt a szobából.
* `IPcheck(String ip)`: Ellenőrzi, hogy van-e már ilyen IP-című eszköz ebben a szobában.
* `getName()`, `getNodes()`, `toString()`: Visszaadják a szoba nevét vagy a benne lévő eszközöket.
* `containsServer()`: Megmondja, hogy található-e szerver a szobában.
* `findNode(String str)`: IP-cím alapján megkeres egy eszközt a szobában.
* `deleteNodes()`: A szoba törlése előtt meghívja a törlést minden benne lévő eszközön.

---

### `NetworkNode`
A három eszköztípus közös ősosztálya, ami a minden eszközben közös adatokat és alapműveleteket foglalja össze.

**Attribútumok:**
* `name`: Az eszköz neve.
* `ip`: Az eszköz IP-címe.
* `pos`: Az eszköz helyzete a rajzfelületen.
* `onoff`: Megmutatja, hogy az eszköz be vagy ki van-e kapcsolva.
* `connections`: A közvetlenül hozzákötött többi eszköz halmaza.
* `cipher`: Az eszköz titkosítója, ami a HTTP üzenetek kódolásához és visszafejtéséhez kell.
* `privatekey`: Az eszköz egyedi titkos kulcsa.
* `nodeType`: Az eszköz típusának neve szövegként, ami a fájlból való visszatöltéshez kell.
* `connectedIps`: A hozzákötött eszközök IP-címei, amik a mentéshez kellenek.

**Metódusok:**
* `NetworkNode(String n, String i, Position p)`: Beállítja a nevet, IP-t, pozíciót és generál egy egyedi kulcsot a titkosítóhoz.
* `prepareForSave()`: Mentés előtt kigyűjti a kapcsolódó eszközök IP-címeit.
* `initAfterLoad()`: Betöltés után létrehozza az üres kapcsolati halmazokat.
* `getConnectedIps()`: Visszaadja a mentett kapcsolódó IP-címeket.
* `addConnection(NetworkNode other)`, `removeConnection(NetworkNode other)`: Mindkét irányban felveszi vagy törli a kapcsolatot két eszköz között.
* `delete()`: Törléskor minden csatlakoztatott szerverről leiratkoztatja az eszközt és bontja a kapcsolatait.
* `toString()`: Név és IP-cím formában adja vissza az eszközt.
* `send(Package p)`, `get(Package p)`: Üzenet küldése és fogadása, amiket a konkrét eszköztípusok külön valósítanak meg.
* `activate()`, `deactivate()`, `status()`: Be- és kikapcsolják az eszközt, illetve visszaadják az állapotát.
* `getIp()`, `getName()`, `getConnections()`: Visszaadják az IP-címet, a nevet és a kapcsolatokat.
* `isServer()`, `isClient()`, `isClever()`: Megmondják, milyen típusú az eszköz (alapból hamisak, a leszármazottak írják felül a sajátjukat).

---

### `ServerNode`
A hálózat szerverét valósítja meg: továbbítja a HTTP üzeneteket, és kezeli az MQTT topicokat meg feliratkozásokat.

**Attribútumok:**
* `capacity`: Maximum hány eszköz csatlakozhat egyszerre a szerverhez.
* `broker`: Tárolja, hogy az egyes MQTT topicokra mely eszközök vannak feliratkozva.
* `savedBrokerIps`: Ugyanez a feliratkozási lista IP-címekkel a fájlba mentéshez.

**Metódusok:**
* `ServerNode(String n, String i, Position p, int c)`, `ServerNode(String n, String i, Position p)`: Létrehoznak egy szervert megadott vagy alapértelmezett (5) kapacitással.
* `prepareForSave()`, `initAfterLoad()`, `getSavedBrokerIps()`: A feliratkozások mentés előtti előkészítését és betöltés utáni inicializálását intézik.
* `isServer()`: Igazat ad vissza, jelezve, hogy ez szerver.
* `connect(NetworkNode node)`, `disconnect(NetworkNode node)`: Csatlakoztat egy eszközt (ha még van hely a szerveren), illetve leválasztja.
* `send(Package p)`: MQTT esetén elküldi a csomagot a topic összes feliratkozójának, HTTP esetén pedig a megadott IP-című eszköznek.
* `get(Package p)`: Fogadja a csomagot, ellenőrzi, hogy jó szerverhez érkezett-e, majd továbbküldi.
* `suscribes(String topic, NetworkNode n)`: Feliratkoztat egy csatlakoztatott eszközt egy MQTT topicra.
* `find(String ip)`: Megkeres egy csatlakoztatott eszközt az IP-címe alapján.
* `getTopics()`, `getBroker()`: Visszaadják a meglévő MQTT topicok listáját, illetve a teljes feliratkozási táblát.
* `unsuscribe(NetworkNode n)`: Leiratkoztat egy eszközt minden topicról, és törli az üressé vált topicokat.
* `removeFromBroker(NetworkNode nn)`: Kiveszi az eszközt az összes topicból.
* `getCapacity()`, `getUsed()`: Visszaadják a szerver maximális kapacitását és az éppen csatlakozó eszközök számát.

---

### `ClientNode`
A felhasználói (kliens) eszközt képviseli, ami többféle protokollt is tudhat használni és üzeneteket vált az okoseszközökkel.

**Attribútumok:**
* `lastmessage`: A legutóbb kapott üzenet szövege.
* `protocols`: Azoknak a protokolloknak a listája, amiket ez a kliens támogat.

**Metódusok:**
* `ClientNode(String n, String i, Position p, List<Protocol> pr)`: Létrehozza a klienst a támogatott protokolljaival.
* `connect(ServerNode server)`, `disconnect(ServerNode server)`: Csatlakozik egy szerverhez vagy bontja a kapcsolatot.
* `isClient()`: Igazat ad vissza, jelezve, hogy ez kliens eszköz.
* `protocolpack(String m, String w, String s, Protocol pr)`: Ellenőrzi, hogy támogatja-e a protokollt, HTTP esetén titkosítja az üzenetet a cél eszköz kulcsával, becsomagolja és elküldi.
* `send(Package p)`: Továbbadja a becsomagolt üzenetet a megfelelő szervernek.
* `get(Package p)`: Fogadja a csomagot, HTTP esetén visszafejti a saját kulcsával, majd elmenti a `lastmessage` mezőbe.
* `getProtocols()`: Visszaadja a támogatott protokollok listáját.

---

### `CleverNode`
Egy okoseszközt (például lámpát vagy szenzort) képvisel, ami egyetlen választott protokollal kommunikál.

**Attribútumok:**
* `state`: Az okoseszköz aktuális állapota, ami a kapott üzenetek alapján frissül.
* `protocol`: Az az egy protokoll (HTTP vagy MQTT), amit az eszköz használ.

**Metódusok:**
* `CleverNode(String n, String i, Position p, Protocol pr)`: Létrehozza az okoseszközt a megadott protokollal.
* `connect(ServerNode server)`, `disconnect(ServerNode server)`: Csatlakoztatja vagy leválasztja az eszközt egy szerverről.
* `isClever()`: Igazat ad vissza, jelezve, hogy ez okoseszköz.
* `protocolpack(String m, String w, String s)`: HTTP esetén megkeresi a cél eszközt és titkosítja neki az üzenetet, majd becsomagolja és elküldi.
* `send(Package p)`: Átadja a csomagot a megadott szervernek.
* `get(Package p)`: Fogadja a csomagot, HTTP esetén visszafejti, majd elmenti az eredményt a `state` mezőbe.

---

## `support` csomag

### `Cipher`
Egyszerű betűeltolásos titkosító osztály, ami a HTTP üzenetek kódolását és visszafejtését végzi.

**Attribútumok:**
* `table`: Az angol kis- és nagybetűket tartalmazó karakterlánc, amin a betűk eltolása történik.
* `private_key`: A titkos kulcs, ami meghatározza, mennyivel tolódnak el az egyes betűk.

**Metódusok:**
* `Cipher(String pk)`: Elmenti a megadott titkos kulcsot.
* `encode(String m)`: Kódolja az üzenet betűit a kulcs alapján, a többi karaktert pedig változatlanul hagyja.
* `decode(String m, String check)`: Ellenőrzi, hogy jó-e a kulcs (ha nem, hibát dob), majd visszaállítja az eredeti szöveget.

---

### `Package`
Az üzeneteket ebbe csomagolja feladó, benne a cél ip-vel vagy topic-al, a közvetítő szerever ip címével és a használt protokollal.

**Attribútumok:**
* `message`: Ebben lesz eltárolva az üzenet.
* `where`: Itt vana cél ip vagy topic.
* `server`: A közvetítő szerver ip címe.
* `protocol`: A használt protokoll.

**Metódusok:**
* `Package(String m, String w, String s, Protocol p)`: A konstruktorban megadott adatok lesznek tárolva az adott csomagban.

---

### `Position`
Ez az osztály tárolja egy adott eszköz pozicióját a rajzvászonon.

**Attribútumok:**
* `x`: Ez tárolja az X tengelyen való pozicióját.
* `y`: Ez tárolja az Y tengelyen való pozicióját.

**Metódusok:**
* `Position(int a, int b)`: Itt kell beállítani az alap poziciót, amit majd késöbb lehet változtatni.
* `distance(Position p)` : Visszadja a távolságot a paraméterül kapott pozició és azon pozicó között, amire meghívták ezt a függvényt.

---

## `Protocols` csomag

### `Protocol`
Ez a protokolok absztrakt ősosztálya, amely tartalmazza az összes alapvető függényüket

**Attribútumok:**
* `name`: Tárolja az adott protokoll nevét.

**Metódusok:**
* `Protocol(String n)` : A konstruktorban meg kell adni z adott protokoll nevét, amit eltárol a `name` vátozóba.
* `pack(String mess, String wh,String se)` : A kapott paraméterek alapján létrehoz egy új csomagot.
* `isMQTT()`: Azt mondja meg, hogy az adott protokoll MQTT protokoll-e. Alapértelmezésként hamisat ad vissza.
* `getName()`: Visszaadja a protokoll nevét.
* `equals(Object o)` : Az .equals függvény felüldefiniálása, hogy két protokoll objektumot a nevük alapján hasonlítson össze.
* `hashCode()` : Szintén egy felüldefiniálás, hogy ezen összehasonlítás elvégézése is a név alapján működjön.

---

### `HTTP`
A `Protocol` oszály egy leszármazottja, amely a HTTP protokollt jelenti

**Metódusok:**
* `HTTP (String name)`: Itt lehet beállítani a protokoll nevét ami csak "HTTP" lehet.

---

### `MQTT`
A `Protocol` oszály egy leszármazottja, amely az MQTT protokollt jelenti

**Metódusok:**
* `MQTT (String name)`: Itt lehet beállítani a protokoll nevét ami csak "MQTT" lehet.
* `isMQTT()`: Felüldefiniálja az ősosztály függvényét, hogy igazat adjon vissza.

---

# `exceptions` csomag

### `InvalidProtocol`

A futás idejű kivételek (`RuntimeException`) leszármazottja. Érvénytelen vagy nem támogatott protokoll használatakor dobódik (például ha egy kliens vagy okoseszköz olyan protokollt próbál alkalmazni egy művelet során, amit nem támogat).

**Metódusok:**
* `InvalidProtocol(String message)`: Létrehozza a kivétel objektumot a megadott hibaüzenettel.

---

### `NetworkNodeNotExists`

A futás idejű kivételek (`RuntimeException`) leszármazottja. Arra az esetre szolgál, amikor egy megadott IP-című vagy nevű hálózati eszköz nem található a modellben vagy az adott szobában.

**Metódusok:**
* `NetworkNodeNotExists(String message)`: Létrehozza a kivétel objektumot a megadott hibaüzenettel.

---

### `TopicDoesNotExists`

A futás idejű kivételek (`RuntimeException`) leszármazottja. Akkor dobódik, amikor egy nem létező vagy még fel nem vett MQTT topicra próbál feliratkozni vagy hivatkozni az alkalmazás vagy egy eszköz.

**Metódusok:**
* `TopicDoesNotExists(String message)`: Létrehozza a kivétel objektumot a megadott hibaüzenettel.

---

### `UnAuthorizedNode`

A futás idejű kivételek (`RuntimeException`) leszármazottja. Jogosulatlan hálózati művelet esetén dobódik (például ha egy eszköz olyan szerveren keresztül próbál üzenetet küldeni, amelyhez nincs csatlakoztatva).

**Metódusok:**
* `UnAuthorizedNode(String str)`: Létrehozza a kivétel objektumot a megadott hibaüzenettel.


# Felhasználói Kézikönyv – Okosotthon modellező 
Az alkalmazás alapvető funkciója, hogy segítse átlátni a felhasználó által épített hálózatot , teszi ezt, úgy hogy vizuálisan megjeleníti az eszközöket és azok kacsolatait, illetve sok más étékes információt. A program működését és használatát az alábbi leírásban mutatom be.


---

## 1. A Felület Felépítése

Az alkalmazás ablaka 4 fő részre oszlik:

1. **Felső Menüsor és Eszköztár (Toolbar):**
   * **File menü:** Új modell létrehozása, meglévő mentése vagy betöltése.
   * **Gombsor:** Gyorsgombok szobák, eszközök felvételéhez, üzenetküldéshez, MQTT feliratkozáshoz, kapcsolatok kezeléséhez és elemek törléséhez.
2. **Bal oldali Struktúra Fa (Projekt Fa):**
   * Kilistázza a létrehozott hálózati modelleket, a bennük lévő szobákat, valamint a szobákban található szervereket, klienseket és okoseszközöket.
3. **Középső Rajzvászon (Canvas):**
   * Vizuálisan jeleníti meg az eszközöket és a közöttük lévő kapcsolatokat.
   * Nyomon követheti az egérrel mozgatható ikonokat és az üzenetek útját jelző mozgó piros pontokat.
4. **Alsó Napló (Log Area):**
   * Szövegesen megjeleníti a hálózatban történő eseményeket: üzenetek elküldését, titkosítását, továbbítását és beérkezését.

---

## 2. Első Lépések: Hálózat Felépítése

### 2.1. Új Modell Létrehozása
1. Kattintson a felső **File -> New Model** menüpontra.
2. A felugró ablakban adja meg a hálózati modell nevét (pl. *Otthoni_Hálózat*).
3. Az új modell megjelenik a bal oldali fában.

### 2.2. Szoba Hozzáadása
1. Jelölje ki az aktív modellt a bal oldali fában.
2. Kattintson az **New Room** gombra a felső eszköztárban.
3. Adja meg a szoba nevét (pl. *Nappali* vagy *Konyha*).

---

## 3. Eszközök Felvétele és Kezelése

### 3.1. Új Eszköz Létrehozása
Kattintson az **New Device** gombra. A felugró ablakban adja meg az eszköz alapadadatait:
* **Név:** Az eszköz egyedi megnevezése (pl. *Raspberrry*, *Telefon*, *OkosRedőny*, stb...).
* **IP-cím:** Egyedi hálózati azonosító (pl. `192.168.1.10`). *Fontos: Egy modellen belül két eszköznek nem lehet azonos IP-címe!*
* **Típus kiválasztása:**
  1. **Szerver (ServerNode):** Meg kell adni a maximális **Kapacitást** (hány eszköz csatlakozhat hozzá egyidejűleg).
  2. **Kliens (ClientNode):** Kiválasztható, hogy mely protokollokat támogatja (HTTP, MQTT vagy mindkettő).
  3. **Okoseszköz (CleverNode):** Egyetlen protokollt (HTTP vagy MQTT) használhat.
* **MQTT Topics:** Amennyiben protokollnak MQTT-t válaszotta egy okoseszköz hozzáadásánál, akkor megjelenik egy új rész, ahol legfeljebb 3 topicot lehet megdani, amit ez az adott okoseszköz használ és később kliensek ezekre a topicokra tudnak feliratkozni és üzenetet küldeni. A topic beírása után a szöveges mezőbe a `+` gombbal lehet hozzáadni és a `-` gombbal lehet törlöni a kijelölt topicokat.

> **Fontos:** EGy szobába először egy szervert kell felvenn és csak ezután lehet más típusú eszközöket felvenni
> **Megjegyzés:** Kliens és okoseszköz hozzáadásakor ki kell választania legalább egy olyan szervert a szobában, amelyhez az eszköz csatlakozik,!

### 3.2. Eszközök Mozgatása és Adatainak Megtekintése
* **Mozgatás:** Nyomja le az egér bal gombját a középső vásznon lévő eszköz ikonján, és húzza a kívánt helyre.
* **Részletek megtekintése:** Kattintson **duplán** egy eszköz ikonjára a vásznon. Egy felugró ablak részletes tájékoztatást ad az eszköz állapotáról, IP-címéről, protokolljairól vagy a szerverre csatlakoztatott többi eszközről.

---

## 4. Kapcsolatok Kezelése

* **Kapcsolat Hozzáadása (Add Connection):**
  * Jelöljön ki egy kliens vagy okoseszközt, majd kattintson az **Add Connection** gombra ahol a model meglévő szervereihez való csatlakoztatást teheti meg, hogy kijelöli, mely szerverekhez akar csatlakozni.
* **Kapcsolat Bontása (Remove Connection):**
  * Meglévő eszköz és szerver közötti kapcsolat megszüntetésére szolgál.

---

## 5. Üzenetküldés és Szimuláció

### 5.1. Üzenet Küldése (Send Message)
1. Jelölje ki a küldő eszközt (Kliens vagy Okoseszköz) a fában vagy a vásznon.
2. Kattintson a **Send Message** gombra.
3. A felugró ablakban töltse ki a mezőket:
   * **Üzenet szövege:** A továbbítani kívánt tartalom vagy parancs (pl. `TURN_ON`).
   * **Protokoll kiválasztása:** HTTP vagy MQTT (kliensek esetén választható).
   * **Szerver kiválasztása:** Melyik szerveren vgay szervereken keresztül haladjon át az üzenet.
   * **Célállomás kiválasztása:** A célba vett eszköz IP-címe vagy topic neve protokoltól függően.
4. Kattintson az **OK** gombra.

### 5.2. Mi történik a szimuláció során?
* **Animáció:** A középső rajzfelületen egy **piros pont** indul el a küldő eszköztől a szerver felé, majd a szervertől a célállomásig(vagy MQTT esetén minden topicra feliratkozott eszközhöz).
* **HTTP Üzenetek:** Az üzenet tartalma automatikusan titkosításra kerül a küldő oldalon, és csak a célállomás képes azt visszafejteni a saját titkos kulcsával.
* **Naplózás:** Az alsó szövegdobozban lépésről lépésre látható az üzenet útja, a titkosított és a visszafejtett szöveg.

### 5.3. MQTT Feliratkozás (Subscribe MQTT)
1. Jelöljön ki egy MQTT-t támogató kliens eszközt.
2. Kattintson a **Subscribe** gombra.
3. Válassza ki a kívánt **Topic** (témakör) nevét (pl. `otthon/vilagitas`).
4. Ha egy másik eszköz erre a topicra küld üzenetet a szerver irányába, a feliratkozott eszköz automatikusan megkapja azt.

---

## 6. Elemek Törlése

* **Eszköz törlése (Remove Device):** Jelölje ki az eszközt és kattintson a **Remove Device** gombra.
  * *Biztonsági szabály:* Egy szoba legutolsó szervere nem törölhető, ha nem maradna a szobában más szerver.
* **Szoba törlése (Remove Room):** Törli a szobát és a benne található összes eszközt.
* **Modell törlése (Remove Model):** Törli a teljes hálózati modellt.

---

## 7. Mentés és Betöltés

1. **Mentés (Save):**
   * Kattintson a **File -> Save** opcióra.
   * Adja meg a fájl nevét kiterjesztés nélkül a felugró ablakban.
   * A program minden modellt, szobát, eszközt és MQTT feliratkozást elment egy JSON formátumú fájlba.
2. **Betöltés (Load):**
   * Kattintson a **File -> Load** opcióra.
   * Adja meg a fájl nevét kiterjesztés nélkül a felugró ablakban.
   * A megadott mentési fájlból a hálózati topológia és az eszközök kapcsolatai hiánytalanul helyreállnak.