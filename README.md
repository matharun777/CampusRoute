# CampusRoute: Shortest Walking Routes on a Campus Map

![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg) ![Java](https://img.shields.io/badge/Java-11%2B-blue) ![Swing](https://img.shields.io/badge/GUI-Swing-lightgrey)

CampusRoute is a Java desktop application that finds the shortest way between two places on a campus and
gives walking directions. It can also plan a round trip through several places and show the shortest network
of paths that connects the whole campus. It uses only the JDK, without any library.

![Route from the main gate to Academic Block 2](docs/screenshots/route.png)

---

## Problem Statement

New students and visitors do not know the campus. A printed map shows where the buildings are, but not which
way is shortest, whether there are stairs on the way, or what to do when a path is closed for repair work.

## Features

| Tab | What it does |
|-----|--------------|
| **Route** | Shortest route with distance, walking time and turn-by-turn directions. Can avoid stairs. Compares Dijkstra, A* and BFS |
| **Tour** | Round trip through any number of places in a short order. Compares the approximate order with the best possible one |
| **Network** | Shortest set of paths that still connects every place |

- **Click a building** to start or end there, or to add it to the tour
- **Click a path to close it.** The route, the tour and the network change at once
- Open your own campus map from a text file, and save the map with its closed paths
- Recent routes are remembered, and directions can be saved as a text file
- Keyboard shortcuts for the menu, and distances on the map if you want them

## Screenshots

| Tour | Network | Closed path |
|------|---------|-------------|
| ![](docs/screenshots/tour.png) | ![](docs/screenshots/network.png) | ![](docs/screenshots/closed.png) |

## Installation and Usage

You need a **JDK, version 11 or newer**.

```bash
git clone https://github.com/matharun777/CampusRoute.git
cd CampusRoute
```

| | Windows | Linux / Mac |
|---|---------|-------------|
| Start | `run.bat` | `./run.sh` |
| Run the tests | `test.bat` | `./test.sh` |

> The sample campus is an invented layout with 18 places, not a survey of a real campus.

## Using Your Own Map

A map is a text file with one item per line. All positions and sizes are in metres, measured from the top
left corner. Open it with **File > Open map**.

```
MAP   | My Campus | 900 | 600
AREA  | LAWN      | Front Lawn | 200 | 300 | 80 | 50
PLACE | Gate      | G1  | Main Gate       | 50  | 500
PLACE | Junction  | J1  | Main Circle     | 200 | 450
PLACE | Academic  | AB1 | Academic Block  | 250 | 320
PATH  | G1 | J1  | ROAD
PATH  | J1 | AB1 | STAIRS
```

- Place types: `Academic`, `Hostel`, `Facility`, `Gate` and `Junction`. A junction is only a bend or a
  crossing, so it is not in the lists.
- Path types: `ROAD`, `WALKWAY` and `STAIRS`. Add `| CLOSED` at the end for a closed path.
- Area types: `LAWN`, `GROUND` and `WATER`. They are only drawn.

If there is a mistake in the file, the message names the line.

## Algorithms

The campus is a weighted graph: places are vertices, paths are edges, and the weight is the length in metres.

| Task | Algorithm | Time |
|------|-----------|------|
| Shortest route | Dijkstra with our own binary heap | O((V + E) log V) |
| Shortest route, less work | A* with the straight-line distance as estimate | O((V + E) log V) |
| Fewest junctions | Breadth-first search | O(V + E) |
| Network | Kruskal with a heap and union-find | O(E log E) |
| Tour | Nearest neighbour, then 2-opt | O(n²) for each round |
| Best tour, up to 10 stops | Backtracking with a bound | O(n!) in the worst case |

**Dijkstra and A\*.** Both give the same distance. A* looks towards the destination first. This is safe
because a straight line is never longer than the way on foot. From the main gate to Academic Block 2:

| Algorithm | Distance | Places checked |
|-----------|----------|----------------|
| Dijkstra | 660 m | 22 |
| A* | 660 m | 11 |
| BFS | 734 m | 26 |

**Tour.** Visiting many places in the best order is the travelling salesman problem. Nearest neighbour is
quick but can leave long ways for the end. 2-opt then reverses parts of the tour while that makes it shorter.
For the tour in the screenshot, the lengths are 4,011 m, 3,373 m after 2-opt, and 3,265 m for the best
possible order.

**Directions.** The cross product of two path directions tells left from right, and together with the dot
product it gives the angle of the turn. Walking time uses 75 m per minute, and 40 m per minute on stairs.

## Class Diagram

```mermaid
classDiagram
    class Place {
        <<abstract>>
        -String id
        -String name
        -double x
        -double y
        +getTypeName()* String
        +canVisit() boolean
        +distanceTo(Place) double
    }
    class Path {
        -PathType type
        -boolean closed
        +otherEnd(Place) Place
        +getLength() double
    }
    class CampusMap {
        +addPlace(Place)
        +addPath(Place, Place, PathType) Path
        +pathsFrom(Place) List
    }
    class RouteFinder {
        <<interface>>
        +getName() String
        +find(CampusMap, Place, Place, RouteOptions) Route
    }
    class ShortestPathFinder {
        <<abstract>>
        #estimate(Place, Place)* double
    }

    Place <|-- AcademicBlock
    Place <|-- Hostel
    Place <|-- Facility
    Place <|-- Gate
    Place <|-- Junction
    CampusMap *-- Place
    CampusMap *-- Path
    Path --> Place
    RouteFinder <|.. ShortestPathFinder
    RouteFinder <|.. FewestJunctionsFinder
    ShortestPathFinder <|-- DijkstraFinder
    ShortestPathFinder <|-- AStarFinder
    ShortestPathFinder ..> MinHeap
    SpanningTree ..> MinHeap
    SpanningTree ..> DisjointSet
    TourPlanner ..> RouteFinder
    RouteFinder ..> Route
```

Dijkstra and A* share one `find` method in `ShortestPathFinder`. They only differ in `estimate`, so each of
the two classes has a few lines.

## Syllabus Mapping

| Course | Where it is used |
|--------|------------------|
| 23CSE111 Object Oriented Programming | Abstract classes, interfaces, inheritance, polymorphism, generics (`MinHeap<T>`, `DisjointSet<T>`), exceptions, collections, files, serialization (`History`), UML |
| 23CSE203 Data Structures and Algorithms | Graph, heap, union-find, shortest paths, minimum spanning tree, greedy algorithms |
| 23MAT116 Discrete Mathematics | Graph theory, shortest paths, travelling salesman problem |
| 23MAT117 Linear Algebra | Dot product and angle between vectors, for the directions |

## Tests

`CampusRouteTests` has 33 checks and needs no test library. For example, it compares Dijkstra and A* with the
Floyd-Warshall algorithm for every pair of places on the sample map.

## Project Structure

```
CampusRoute/
├── src/campusroute/
│   ├── Main.java     # starts the program
│   ├── model/        # Place and its subclasses, Path, CampusMap
│   ├── ds/           # MinHeap, DisjointSet
│   ├── algo/         # route finders, spanning tree, tour planner, directions
│   ├── io/           # map files, history
│   └── ui/           # window, map and tabs
├── test/             # tests
├── data/             # sample map
├── docs/             # screenshots
└── run.sh, run.bat, test.sh, test.bat
```

The recent routes are kept in the file `.campusroute-history` in your home folder.

## Future Scope
- Draw and move places with the mouse instead of editing the file
- Zoom for big maps
- Prefer paths with shade or lights
- Routes inside buildings, floor by floor

## Author

**M.A. Tharun**, B.Tech Computer Science and Engineering, Amrita Vishwa Vidyapeetham, Coimbatore
([GitHub](https://github.com/matharun777) · [LinkedIn](https://www.linkedin.com/in/m-a-tharun-380266229/))

## License

This project is licensed under the [MIT License](LICENSE).
