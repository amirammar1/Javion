package ch.epfl.javions.gui;

import ch.epfl.javions.Preconditions;
import javafx.scene.image.Image;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;

/**
 * This class represents the manager of tile extracted with
 * <a href="https://www.openstreetmap.org/#map=1/4/0">OpenStreetMap</a>
 *
 * @author Amir Ammar(361110)
 * @Since Step 8
 */

public final class TileManager {

    //Initialisation of constants
    private static final int INITIAL_CAPACITY = 100;
    private static final float LOAD_FACTOR = .75F;
    //Declaration of the private attribute
    private final Path pathFolderDisk;
    private final String serverName;
    private final LinkedHashMap<TileId, Image> linkedHashMap;

    /**
     * The constructor fot the TileManager class
     *
     * @param pathFolderDisk (Path)
     * @param serverName     (String)
     */
    public TileManager(Path pathFolderDisk, String serverName) {
        this.pathFolderDisk = pathFolderDisk;
        this.serverName = serverName;
        linkedHashMap = new LinkedHashMap<>(INITIAL_CAPACITY, LOAD_FACTOR, true);
    }

    /**
     * Method that returns the image corresponding of the tileId
     *
     * @param tileId (TileId)
     * @return image (Image)
     * @throws IOException if there is a problem during file manipulation or the request
     */
    public Image imageForTileAt(TileId tileId) throws IOException {

        //Try to find tile in memory
        if (linkedHashMap.containsKey(tileId)) return linkedHashMap.get(tileId);

        Path pathDirectory = pathFolderDisk.resolve(tileId.zoom + "/" + tileId.x);
        Path pathImage = pathDirectory.resolve(tileId.y() + ".png");

        //Try to find tile in disk
        if (Files.exists(pathImage)) {
            InputStream inputStream = new FileInputStream(pathImage.toFile());
            Image image = new Image(inputStream);
            linkedHashMap.put(tileId, image);
            return image;
        }

        //Import tile from the server
        //StringJoiner could be useful but both method are correct (we asked an assistant)
        URL u = new URL(
                "https://" + serverName + "/" + tileId.zoom + "/" + tileId.x + "/" + tileId.y + ".png");
        URLConnection c = u.openConnection();
        c.setRequestProperty("User-Agent", "Javions");
        Files.createDirectories(pathDirectory);

        try (InputStream inputStream = c.getInputStream();
             OutputStream outputStream = new FileOutputStream(pathImage.toString())) {
            byte[] bytesRead = inputStream.readAllBytes();
            outputStream.write(bytesRead);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytesRead);
            Image image = new Image(byteArrayInputStream);
            linkedHashMap.put(tileId, image);
            return image;
        }
    }

    /**
     * This record represents a tile with a specific zoom and coordinates expressed in web Mercator
     *
     * @author Amir Ammar(361110)
     * @Since Step 8
     */
    public record TileId(int zoom, int x, int y) {

        private static final int VALID_LOWER_BOUND = 0;

        /**
         * The constructor of TileId record
         *
         * @param zoom (int)
         * @param x    (int)
         * @param y    (int)
         * @throws IllegalArgumentException iff the zoom and the coordinates are not valid
         */
        public TileId {
            Preconditions.checkArgument(isValid(zoom, x, y));
        }

        /**
         * Method that checks if the zoom and the coordinates expressed in web Mercator are valid
         *
         * @param zoom (int)
         * @param x    (int)
         * @param y    (int)
         * @return validity (boolean)
         */
        public static boolean isValid(int zoom, int x, int y) {
            //Check if Zoom is 0 so there is only one tile (with coordinate (0,0) )
            if (zoom == 0) return x == 0 && y == 0;
            return VALID_LOWER_BOUND <= x && x < Math.scalb(1, zoom)
                    && VALID_LOWER_BOUND <= y && y < Math.scalb(1, zoom);
        }
    }

}
