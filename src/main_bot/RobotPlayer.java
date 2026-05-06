package main_bot;

import battlecode.common.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;


/**
 * RobotPlayer is the class that describes your main robot strategy.
 * The run() method inside this class is like your main function: this is what we'll call once your robot
 * is created!
 */
public class RobotPlayer {
    /**
     * We will use this variable to count the number of turns this robot has been alive.
     * You can use static variables like this to save any information you want. Keep in mind that even though
     * these variables are static, in Battlecode they aren't actually shared between your robots.
     */
    static int turnCount = 0;

    /**
     * A random number generator.
     * We will use this RNG to make some random moves. The Random class is provided by the java.util.Random
     * import at the top of this file. Here, we *seed* the RNG with a constant number (6147); this makes sure
     * we get the same sequence of numbers every time this code is run. This is very useful for debugging!
     */
    static final Random rng = new Random(6147);

    /** Array containing all the possible movement directions. */
    static final Direction[] directions = {
        Direction.NORTH,
        Direction.NORTHEAST,
        Direction.EAST,
        Direction.SOUTHEAST,
        Direction.SOUTH,
        Direction.SOUTHWEST,
        Direction.WEST,
        Direction.NORTHWEST,
    };

    /**
     * run() is the method that is called when a robot is instantiated in the Battlecode world.
     * It is like the main function for your robot. If this method returns, the robot dies!
     *
     * @param rc  The RobotController object. You use it to perform actions from this robot, and to get
     *            information on its current status. Essentially your portal to interacting with the world.
     **/
    @SuppressWarnings("unused")
    public static void run(RobotController rc) throws GameActionException {
        // Hello world! Standard output is very useful for debugging.
        // Everything you say here will be directly viewable in your terminal when you run a match!
        System.out.println("I'm alive");

        // You can also use indicators to save debug notes in replays.
        rc.setIndicatorString("Hello world!");

        while (true) {
            // This code runs during the entire lifespan of the robot, which is why it is in an infinite
            // loop. If we ever leave this loop and return from run(), the robot dies! At the end of the
            // loop, we call Clock.yield(), signifying that we've done everything we want to do.

            turnCount += 1;  // We have now been alive for one more turn!

            // Try/catch blocks stop unhandled exceptions, which cause your robot to explode.
            try {
                // The same run() function is called for every robot on your team, even if they are
                // different types. Here, we separate the control depending on the UnitType, so we can
                // use different strategies on different robots. If you wish, you are free to rewrite
                // this into a different control structure!
                switch (rc.getType()){
                    case SOLDIER: runSoldier(rc); break; 
                    case MOPPER: runMopper(rc); break;
                    case SPLASHER: break; // Consider upgrading examplefuncsplayer to use splashers!
                    default: runTower(rc); break;
                    }
                }
             catch (GameActionException e) {
                // Oh no! It looks like we did something illegal in the Battlecode world. You should
                // handle GameActionExceptions judiciously, in case unexpected events occur in the game
                // world. Remember, uncaught exceptions cause your robot to explode!
                System.out.println("GameActionException");
                e.printStackTrace();

            } catch (Exception e) {
                // Oh no! It looks like our code tried to do something bad. This isn't a
                // GameActionException, so it's more likely to be a bug in our code.
                System.out.println("Exception");
                e.printStackTrace();

            } finally {
                // Signify we've done everything we want to do, thereby ending our turn.
                // This will make our code wait until the next turn, and then perform this loop again.
                Clock.yield();
            }
            // End of loop: go back to the top. Clock.yield() has ended, so it's time for another turn!
        }

        // Your code should never reach here (unless it's intentional)! Self-destruction imminent...
    }


    /**
     * Run a single turn for towers.
     * This code is wrapped inside the infinite loop in run(), so it is called once per turn.
     */
    public static void runTower(RobotController rc) throws GameActionException{
        // Pick a direction to build in.
        Direction dir = directions[rng.nextInt(directions.length)];
        MapLocation nextLoc = rc.getLocation().add(dir);
        // Pick a random robot type to build.
        int robotType ; // rng.nextInt(3);
        if (turnCount < 150) robotType = 0;
        else if (turnCount < 800) robotType = rng.nextInt(2);
        else robotType = rng.nextInt(3);
        if (robotType == 0 && rc.canBuildRobot(UnitType.SOLDIER, nextLoc)){
            rc.buildRobot(UnitType.SOLDIER, nextLoc);
            System.out.println("BUILT A SOLDIER");
        }
        else if (robotType == 1 && rc.canBuildRobot(UnitType.MOPPER, nextLoc)){
            rc.buildRobot(UnitType.MOPPER, nextLoc);
            System.out.println("BUILT A MOPPER");
        }
        else if (robotType == 2 && rc.canBuildRobot(UnitType.SPLASHER, nextLoc)){
            // rc.buildRobot(UnitType.SPLASHER, nextLoc);
            // System.out.println("BUILT A SPLASHER");
            rc.setIndicatorString("SPLASHER NOT IMPLEMENTED YET");
        }

        // Read incoming messages
        Message[] messages = rc.readMessages(-1);
        for (Message m : messages) {
            System.out.println("Tower received message: '#" + m.getSenderID() + " " + m.getBytes());
        }

        // TODO: can we attack other bots?
    }


    // explore decision 
    static Direction lastDir = null;
    static MapLocation enemyGuess = null;

    static Direction soldierExploration(RobotController rc) throws GameActionException {
        MapInfo[] tiles = rc.senseNearbyMapInfos();
        int[] score = new int[64];
        MapLocation myLoc = rc.getLocation();

        for (MapInfo tile : tiles) {
            Direction dir = myLoc.directionTo(tile.getMapLocation());
            int i = dir.ordinal();
            if (tile.getPaint() == PaintType.EMPTY) score[i] += 4;
            if (tile.getPaint().isEnemy()) score[i] += 3;
            if (tile.getPaint().isAlly()) score[i] -= 6;
            if (!tile.isPassable()) score[i] -= 100;
        }

        Direction bestDir = null;
        int bestScore = -9999;

        for (Direction dir : directions) {
            int s = score[dir.ordinal()];
            if (lastDir != null && dir == lastDir) s += 2;
            if (lastDir != null && dir == lastDir.opposite()) s -= 6;
            if (s > bestScore && rc.canMove(dir)) {
                bestScore = s;
                bestDir = dir;
            }
        }

        if (bestDir != null) lastDir = bestDir;
        return bestDir;
    }


    static void soldierMove(RobotController rc, Direction dir) throws GameActionException {
        if (dir == null) return;

        MapLocation myLoc = rc.getLocation();
        MapLocation next = myLoc.add(dir);

        if (!rc.onTheMap(next)) return;

        // paint tile tujuan supaya tidak kena penalti
        if (rc.canSenseLocation(next)) {
            MapInfo info = rc.senseMapInfo(next);
            if (!info.getPaint().isAlly() && rc.canAttack(next)) {
                rc.attack(next);
            }
        }

        if (rc.canMove(dir)) {
            rc.move(dir);
        }

        MapLocation cur = rc.getLocation();
        if (rc.canSenseLocation(cur)) {
            MapInfo info = rc.senseMapInfo(cur);
            if (!info.getPaint().isAlly() && rc.canAttack(cur)) {
                rc.attack(cur);
            }
        }
    }

    /**
     * Run a single turn for a Soldier.
     * This code is wrapped inside the infinite loop in run(), so it is called once per turn.
     */
    static MapLocation targetRuin = null;

    public static void runSoldier(RobotController rc) throws GameActionException {
        MapLocation myLoc = rc.getLocation();
        rc.setIndicatorString(
            "ruin=" + targetRuin +
            " paint=" + rc.getPaint()
        );

        // reset ruin jika sudah jadi tower
        if (targetRuin != null && rc.canSenseLocation(targetRuin)) {
            RobotInfo r = rc.senseRobotAtLocation(targetRuin);
            if (r != null) {
                targetRuin = null;
            }
        }

        // cari ruin jika belum ada target
        if (targetRuin == null) {
            MapInfo[] tiles = rc.senseNearbyMapInfos();
            for (MapInfo tile : tiles) {

                if (tile.hasRuin()) {
                    MapLocation loc = tile.getMapLocation();
                    RobotInfo r = rc.senseRobotAtLocation(loc);

                    if (r != null) continue;
                    
                    boolean claimed = false;
                    for (Direction d : directions) {
                        MapLocation check = loc.add(d);

                        if (rc.onTheMap(check) && rc.canSenseLocation(check)) {
                            if (rc.senseMapInfo(check).getMark() != PaintType.EMPTY) {
                                RobotInfo[] bots = rc.senseNearbyRobots(loc, 8, rc.getTeam());

                                if (bots.length > 0) {
                                    claimed = true;
                                    break;
                                }
                            }
                        }
                    }

                    if (!claimed) {
                        targetRuin = loc;
                        break;
                    }
                }
            }
        }

        // jika ada ruin target
        if (targetRuin != null) {
            int dist = myLoc.distanceSquaredTo(targetRuin);
            if (dist > 2) {
                Direction dir = myLoc.directionTo(targetRuin);
                soldierMove(rc, dir);
            }

            // mark pattern
            Direction dir = myLoc.directionTo(targetRuin);
            MapLocation shouldBeMarked = targetRuin.subtract(dir);

            if (rc.onTheMap(shouldBeMarked) && rc.canSenseLocation(shouldBeMarked)) {
                MapInfo info = rc.senseMapInfo(shouldBeMarked);
                if (info.getMark() == PaintType.EMPTY &&
                    rc.canMarkTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, targetRuin)) {
                    rc.markTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, targetRuin);
                }
            }

            // isi pattern
            MapLocation unfinishedTile = null;
            boolean patternComplete = true;
            boolean paintedSomething = false;

            for (MapInfo tile : rc.senseNearbyMapInfos(targetRuin, 8)) {
                if (tile.getMark() != tile.getPaint() && tile.getMark() != PaintType.EMPTY) {
                    patternComplete = false;
                    MapLocation loc = tile.getMapLocation();

                    if (unfinishedTile == null || myLoc.distanceSquaredTo(loc) < myLoc.distanceSquaredTo(unfinishedTile)) {
                        unfinishedTile = loc;
                    }

                    boolean secondary = tile.getMark() == PaintType.ALLY_SECONDARY;
                    if (rc.canAttack(tile.getMapLocation())) {
                        rc.attack(tile.getMapLocation(), secondary);
                        paintedSomething = true;
                    }
                }
            }

            if (patternComplete) {
                targetRuin = null;
                return;
            }

            // movement ke unfinished tile
            if (!paintedSomething && unfinishedTile != null) {
                Direction moveDir = myLoc.directionTo(unfinishedTile);

                if (!rc.canMove(moveDir)) moveDir = moveDir.rotateLeft();
                if (!rc.canMove(moveDir)) moveDir = moveDir.rotateRight();

                if (rc.canMove(moveDir)) soldierMove(rc, moveDir);
                else {
                    Direction orbit = myLoc.directionTo(targetRuin).rotateLeft();
                    soldierMove(rc, orbit);
                }
            }

            if (unfinishedTile != null) {
                rc.setIndicatorDot(unfinishedTile, 0, 255, 0);
            }

            rc.setIndicatorDot(targetRuin, 255, 0, 0);

            if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, targetRuin)) {
                rc.completeTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, targetRuin);
                rc.setIndicatorString("BUILT TOWER");
                targetRuin = null;
            }
            return;
        }

        // explore
        Direction dir = soldierExploration(rc);
        if (dir == null) {
            dir = directions[rng.nextInt(directions.length)];
        }
        soldierMove(rc, dir);
    }

    static void moveSmart(RobotController rc, Direction dir) throws GameActionException {

        if (dir == null) return;

        Direction[] tryDirs = {
            dir,
            dir.rotateLeft(),
            dir.rotateRight(),
            dir.rotateLeft().rotateLeft(),
            dir.rotateRight().rotateRight(),
            dir.rotateLeft().rotateLeft().rotateLeft(),
            dir.rotateRight().rotateRight().rotateRight()
        };

        for (Direction d : tryDirs) {
            if (rc.canMove(d)) {
                rc.move(d);
                return;
            }
        }
    }

    static Direction mopperExploration(RobotController rc) throws GameActionException {
        MapLocation myLoc = rc.getLocation();
        MapInfo[] tiles = rc.senseNearbyMapInfos();

        Direction bestDir = null;
        int bestScore = -999;

        for (MapInfo tile : tiles) {
            Direction dir = myLoc.directionTo(tile.getMapLocation());
            if (!rc.canMove(dir)) continue;

            int score = 0;

            // prefer ally territory
            if (tile.getPaint().isAlly()) score += 5;
            if (tile.getPaint() == PaintType.EMPTY) score += 2;
            if (tile.getPaint().isEnemy()) score -= 4;

            // bias ke arah musuh
            if (enemyGuess != null) {
                Direction enemyDir = myLoc.directionTo(enemyGuess);
                if (dir == enemyDir) score += 3;
                else if (dir == enemyDir.rotateLeft() || dir == enemyDir.rotateRight()) score += 2;
            }

            if (!tile.isPassable()) score -= 100;

            if (score > bestScore) {
                bestScore = score;
                bestDir = dir;
            }
        }
        return bestDir;
    }

    /**
     * Run a single turn for a Mopper.
     * This code is wrapped inside the infinite loop in run(), so it is called once per turn.
     */
    public static void runMopper(RobotController rc) throws GameActionException {
        MapLocation myLoc = rc.getLocation();
        if (enemyGuess == null) {
            enemyGuess = new MapLocation(
                rc.getMapWidth() - myLoc.x - 1,
                rc.getMapHeight() - myLoc.y - 1
            );
        }

        RobotInfo[] enemiesClose = rc.senseNearbyRobots(2, rc.getTeam().opponent());

        // supply paint ke soldier
        RobotInfo[] allies = rc.senseNearbyRobots(2, rc.getTeam());
        for (RobotInfo ally : allies) {
            if (ally.getType() == UnitType.SOLDIER) {
                if (ally.getPaintAmount() < 35 && rc.getPaint() > 60) {
                    if (rc.canTransferPaint(ally.location, 20)) {
                        rc.transferPaint(ally.location, 20);
                        return;
                    }
                }
            }
        }

        // mop swing kalau enemy
        if (enemiesClose.length >= 2) {
            for (Direction d : new Direction[]{
                    Direction.NORTH, Direction.SOUTH,
                    Direction.EAST, Direction.WEST}) {

                if (rc.canMopSwing(d)) {
                    rc.mopSwing(d);
                    return;
                }
            }
        }

        // bersihin enemy paint terdekat
        MapInfo[] tiles = rc.senseNearbyMapInfos();
        MapLocation enemyPaint = null;
        int bestDist = 999;

        for (MapInfo tile : tiles) {
            if (tile.getPaint().isEnemy()) {
                int d = myLoc.distanceSquaredTo(tile.getMapLocation());
                if (d < bestDist) {
                    bestDist = d;
                    enemyPaint = tile.getMapLocation();
                }
            }
        }

        if (enemyPaint != null) {
            Direction dir = myLoc.directionTo(enemyPaint);
            moveSmart(rc, dir);
            if (rc.canAttack(enemyPaint)) {
                rc.attack(enemyPaint);
            }
            return;
        }

        // maju jika ada musuh agak dekat
        RobotInfo[] enemies = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        if (enemies.length > 0) {
            MapLocation closest = enemies[0].location;
            int best = myLoc.distanceSquaredTo(closest);

            for (RobotInfo e : enemies) {
                int d = myLoc.distanceSquaredTo(e.location);
                if (d < best) {
                    best = d;
                    closest = e.location;
                }
            }

            Direction dir = myLoc.directionTo(closest);
            moveSmart(rc, dir);
            return;
        }

        // jalan di ally paint
        Direction safe = mopperExploration(rc);
        if (safe != null) {
            moveSmart(rc, safe);
            return;
        }

        // ke musuh kalau tidak ada ally paint
        Direction dir = myLoc.directionTo(enemyGuess);
        moveSmart(rc, dir);
    }

//     public static void updateEnemyRobots(RobotController rc) throws GameActionException{
//         // Sensing methods can be passed in a radius of -1 to automatically 
//         // use the largest possible value.
//         RobotInfo[] enemyRobots = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
//         if (enemyRobots.length != 0){
//             rc.setIndicatorString("There are nearby enemy robots! Scary!");
//             // Save an array of locations with enemy robots in them for possible future use.
//             MapLocation[] enemyLocations = new MapLocation[enemyRobots.length];
//             for (int i = 0; i < enemyRobots.length; i++){
//                 enemyLocations[i] = enemyRobots[i].getLocation();
//             }
//             RobotInfo[] allyRobots = rc.senseNearbyRobots(-1, rc.getTeam());
//             // Occasionally try to tell nearby allies how many enemy robots we see.
//             if (rc.getRoundNum() % 20 == 0){
//                 for (RobotInfo ally : allyRobots){
//                     if (rc.canSendMessage(ally.location, enemyRobots.length)){
//                         rc.sendMessage(ally.location, enemyRobots.length);
//                     }
//                 }
//             }
//         }
//     }
}
