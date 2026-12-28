package campusroute.io;

import campusroute.model.AcademicBlock;
import campusroute.model.Area;
import campusroute.model.CampusMap;
import campusroute.model.Facility;
import campusroute.model.Gate;
import campusroute.model.Hostel;
import campusroute.model.Junction;
import campusroute.model.Path;
import campusroute.model.PathType;
import campusroute.model.Place;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Reads and writes map files. One item per line, fields separated by "|", all sizes in metres:
 *
 *   MAP   | title | width | height
 *   AREA  | LAWN, GROUND or WATER | name | x | y | width | height
 *   PLACE | Academic, Hostel, Facility, Gate or Junction | id | name | x | y
 *   PATH  | id | id | ROAD, WALKWAY or STAIRS | CLOSED (optional)
 *
 * Empty lines and lines starting with # are skipped.
 */
public final class MapFile {

    private MapFile() {
    }

    public static CampusMap load(File file) throws IOException, MapFormatException {
        try (InputStream in = new FileInputStream(file)) {
            return load(in);
        }
    }

    public static CampusMap load(InputStream in) throws IOException, MapFormatException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8));
        CampusMap map = null;
        int line = 0;
        String text;
        while ((text = reader.readLine()) != null) {
            line++;
            text = text.trim();
            if (text.isEmpty() || text.startsWith("#")) {
                continue;
            }
            String[] fields = text.split("\\|");
            for (int i = 0; i < fields.length; i++) {
                fields[i] = fields[i].trim();
            }
            try {
                if (fields[0].equals("MAP")) {
                    need(fields, 4);
                    map = new CampusMap(fields[1], number(fields[2]), number(fields[3]));
                } else if (map == null) {
                    throw new IllegalArgumentException("the first entry must be MAP");
                } else {
                    addItem(map, fields);
                }
            } catch (IllegalArgumentException e) {
                throw new MapFormatException(line, e.getMessage());
            }
        }
        if (map == null) {
            throw new MapFormatException(line, "the file is empty");
        }
        return map;
    }

    private static void addItem(CampusMap map, String[] f) {
        switch (f[0]) {
            case "AREA":
                need(f, 7);
                map.addArea(new Area(Area.Kind.valueOf(f[1]), f[2],
                        number(f[3]), number(f[4]), number(f[5]), number(f[6])));
                break;
            case "PLACE":
                need(f, 6);
                map.addPlace(createPlace(f[1], f[2], f[3], number(f[4]), number(f[5])));
                break;
            case "PATH":
                need(f, 4);
                Path path = map.addPath(find(map, f[1]), find(map, f[2]), PathType.valueOf(f[3]));
                path.setClosed(f.length > 4 && f[4].equals("CLOSED"));
                break;
            default:
                throw new IllegalArgumentException("unknown entry \"" + f[0] + "\"");
        }
    }

    private static Place createPlace(String type, String id, String name, double x, double y) {
        switch (type) {
            case AcademicBlock.TYPE:
                return new AcademicBlock(id, name, x, y);
            case Hostel.TYPE:
                return new Hostel(id, name, x, y);
            case Facility.TYPE:
                return new Facility(id, name, x, y);
            case Gate.TYPE:
                return new Gate(id, name, x, y);
            case Junction.TYPE:
                return new Junction(id, name, x, y);
            default:
                throw new IllegalArgumentException("unknown place type \"" + type + "\"");
        }
    }

    private static Place find(CampusMap map, String id) {
        Place place = map.getPlace(id);
        if (place == null) {
            throw new IllegalArgumentException("no place has the id \"" + id + "\"");
        }
        return place;
    }

    private static void need(String[] fields, int count) {
        if (fields.length < count) {
            throw new IllegalArgumentException(
                    fields[0] + " needs " + (count - 1) + " values but has " + (fields.length - 1));
        }
    }

    private static double number(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + text + "\" is not a number");
        }
    }

    public static void save(CampusMap map, File file) throws IOException {
        try (PrintWriter out = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            out.println("# CampusRoute map file");
            out.println(join("MAP", map.getTitle(), map.getWidth(), map.getHeight()));
            for (Area a : map.getAreas()) {
                out.println(join("AREA", a.getKind(), a.getName(),
                        a.getX(), a.getY(), a.getWidth(), a.getHeight()));
            }
            for (Place p : map.getPlaces()) {
                out.println(join("PLACE", p.getTypeName(), p.getId(), p.getName(),
                        p.getX(), p.getY()));
            }
            for (Path p : map.getPaths()) {
                String line = join("PATH", p.getA().getId(), p.getB().getId(), p.getType().name());
                out.println(p.isClosed() ? line + " | CLOSED" : line);
            }
            if (out.checkError()) {
                throw new IOException("Could not write " + file.getName());
            }
        }
    }

    private static String join(Object... fields) {
        StringBuilder text = new StringBuilder();
        for (Object field : fields) {
            if (text.length() > 0) {
                text.append(" | ");
            }
            text.append(field);
        }
        return text.toString();
    }
}
