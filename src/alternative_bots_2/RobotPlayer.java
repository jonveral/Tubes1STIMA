package alternative_bots_2;

import battlecode.common.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class RobotPlayer {
    static int turnCount = 0;
    static final Random rng = new Random(6147);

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

    public static void run(RobotController rc) throws GameActionException {
        System.out.println("I'm alive");

        rc.setIndicatorString("Hello world!");

        while (true) {

            turnCount += 1;  

            try {
                switch (rc.getType()){
                    case SOLDIER: runSoldier(rc); break; 
                    case MOPPER: runMopper(rc); break;
                    case SPLASHER: runSplasher(rc);break;
                    default: runTower(rc); break;
                    }
                }
             catch (GameActionException e) {

                System.out.println("GameActionException");
                e.printStackTrace();

            } catch (Exception e) {
                System.out.println("Exception");
                e.printStackTrace();

            } finally {
                Clock.yield();
            }
        }

    }

    // SOLDIER

    public static void runSoldier(RobotController rc) throws GameActionException {
        if (rc.getPaint() < rc.getType().paintCapacity * 0.2) {
            withdrawPaintFromNearby(rc);
        }
        if (rc.isActionReady()) {
            tryPaintNearby(rc);
        }
        if (rc.isMovementReady()) {
            Direction moveDirection = chooseMoveDirection(rc);
            if (moveDirection != null && rc.canMove(moveDirection)) {
                rc.move(moveDirection);
            }
        }
    }

    // SPLASHER

    public static void runSplasher(RobotController rc) throws GameActionException {
        if (rc.getPaint() < rc.getType().paintCapacity * 0.25) {
            withdrawPaintFromNearby(rc);
        }
        if (rc.isActionReady()) {
            splashEnemyPaint(rc);
        }
        if (rc.isMovementReady()) {
            Direction moveDirection = chooseMoveDirection(rc);
            if (moveDirection != null && rc.canMove(moveDirection)) {
                rc.move(moveDirection);
            }
        }
    }

    // MOPPER

    public static void runMopper(RobotController rc) throws GameActionException {
        if (rc.isActionReady()) {
            for (Direction dir : directions) {
                if (rc.canMopSwing(dir)) {
                    rc.mopSwing(dir);
                    return;
                }
            }
        }
        if (rc.isMovementReady()) {
            Direction randomDir = directions[rng.nextInt(directions.length)];
            if (rc.canMove(randomDir)) {
                rc.move(randomDir);
            }
        }
    }

    // TOWER 

    public static void runTower(RobotController rc) throws GameActionException {
        RobotInfo[] enemies =
                rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        if (enemies.length > 0) {
            MapLocation enemyLocation = enemies[0].location;
            if (rc.canAttack(enemyLocation)) {
                rc.attack(enemyLocation);
            }
        }
        if (rc.isActionReady()) {
            Direction spawnDirection =
                    directions[rng.nextInt(directions.length)];
            MapLocation spawnLocation =
                    rc.getLocation().add(spawnDirection);
            if (rc.canBuildRobot(UnitType.SPLASHER, spawnLocation)) {
                rc.buildRobot(UnitType.SPLASHER, spawnLocation);
            }
            else if (rc.canBuildRobot(UnitType.SOLDIER, spawnLocation)) {
                rc.buildRobot(UnitType.SOLDIER, spawnLocation);
            }
        }
    }

    // PAINTING

    public static void tryPaintNearby(RobotController rc)
            throws GameActionException {
        MapLocation myLocation = rc.getLocation();
        MapInfo currentTile = rc.senseMapInfo(myLocation);
        if (!currentTile.getPaint().isAlly()) {
            if (rc.canAttack(myLocation)) {
                rc.attack(myLocation);
                return;
            }
        }

        MapInfo[] nearbyTiles = rc.senseNearbyMapInfos();
        for (MapInfo tile : nearbyTiles) {
            MapLocation tileLocation = tile.getMapLocation();
            if (!tile.getPaint().isAlly()) {
                if (rc.canAttack(tileLocation)) {
                    rc.attack(tileLocation);
                    return;
                }
            }
        }
    }

    public static void splashEnemyPaint(RobotController rc)
            throws GameActionException {
        MapInfo[] nearbyTiles = rc.senseNearbyMapInfos();
        for (MapInfo tile : nearbyTiles) {
            if (!tile.getPaint().isAlly()) {
                MapLocation location = tile.getMapLocation();
                if (rc.canAttack(location)) {
                    rc.attack(location);
                    return;
                }
            }
        }
    }

    // MOVEMENT

    public static Direction chooseMoveDirection(RobotController rc)
            throws GameActionException {
        MapLocation currentLocation = rc.getLocation();
        for (Direction dir : directions) {
            if (!rc.canMove(dir)) {
                continue;
            }
            MapLocation nextLocation = currentLocation.add(dir);
            if (rc.canSenseLocation(nextLocation)) {
                MapInfo tileInfo = rc.senseMapInfo(nextLocation);
                if (!tileInfo.getPaint().isAlly()) {
                    return dir;
                }
            }
        }
        return directions[rng.nextInt(directions.length)];
    }

    public static void withdrawPaintFromNearby(RobotController rc)
            throws GameActionException {
        MapLocation myLocation = rc.getLocation();
        for (Direction dir : directions) {
            MapLocation targetLocation = myLocation.add(dir);
            if (rc.canTransferPaint(targetLocation, -10)) {
                rc.transferPaint(targetLocation, -100);
                return;
            }
        }
    }

}