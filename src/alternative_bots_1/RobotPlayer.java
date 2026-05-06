package alternative_bots_1;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.PaintType;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.UnitType;

public class RobotPlayer {
    static final Random rng = new Random(6147);
    static final Direction[] directions = Direction.values();

    public static void run(RobotController rc) throws GameActionException {
        while (true) {
            try {
                switch (rc.getType()) {
                    case SOLDIER -> runSoldier(rc);
                    case MOPPER -> runMopper(rc);
                    case SPLASHER -> runSplasher(rc);
                    default -> runTower(rc);
                }
            } catch (GameActionException e) {
                System.out.println("GameActionException: " + e.getMessage());
            } finally {
                Clock.yield(); 
            }
        }
    }

    static void runTower(RobotController rc) throws GameActionException {
        if (!rc.isActionReady()) return;
        RobotInfo[] listMusuh = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        if (listMusuh.length > 1 && rc.canAttack(null)) {
            rc.attack(null);
        }
        if (listMusuh.length == 1) {
            MapLocation target = listMusuh[0].getLocation();
            if (rc.canAttack(target)) {
                rc.attack(target);
            }
        }

        if (!rc.isActionReady()) return;
        RobotInfo[] listKawan = rc.senseNearbyRobots(-1, rc.getTeam());
        int sCount = 0, spCount = 0, mCount = 0;
        for (RobotInfo kawan : listKawan) {
            switch (kawan.getType()) {
                case UnitType.SOLDIER -> sCount++;
                case UnitType.SPLASHER -> spCount++;
                case UnitType.MOPPER -> mCount++;
                default -> {}
            }
        }
        if (!rc.isActionReady()) return;
        if (sCount >= 4 && (rc.getMoney() > 3500 || rc.getMoney() > 6500)) {
            if (rc.canUpgradeTower(rc.getLocation())) {
                rc.upgradeTower(rc.getLocation());
                return;
            }
        }
        UnitType calonRobot;
        if (sCount < spCount * 3) {
            calonRobot = UnitType.SOLDIER;
        } else if (mCount < spCount) {
            calonRobot = UnitType.MOPPER;
        } else {
            calonRobot = UnitType.SPLASHER;
        }
        for (Direction d : directions) {
            MapLocation spawnLoc= rc.getLocation().add(d);
            if (rc.canBuildRobot(calonRobot, spawnLoc)) {
                rc.buildRobot(calonRobot, spawnLoc); 
                return;
            }
        }
    }

    static UnitType tentukanJenisTower(RobotController rc) throws GameActionException {
        if (rc.getMoney() < 600) {
            return UnitType.LEVEL_ONE_MONEY_TOWER;
        }
        if (rc.senseNearbyRobots(-1, rc.getTeam().opponent()).length > 2) {
            return UnitType.LEVEL_ONE_DEFENSE_TOWER;
        }
        int totalTower = rc.getNumberTowers();
        int rotasi = totalTower % 5; 
        return switch (rotasi) {
            case 0, 2 -> UnitType.LEVEL_ONE_PAINT_TOWER;
            case 1, 3 -> UnitType.LEVEL_ONE_MONEY_TOWER;
            default -> UnitType.LEVEL_ONE_DEFENSE_TOWER;
        };
    }

    static void runSoldier(RobotController rc) throws GameActionException {
        if (rc.getPaint() < rc.getType().paintCapacity * 0.5) {
            pergiRefill(rc);
        }
        MapInfo[] listPetak = rc.senseNearbyMapInfos();
        boolean aksiTerpakai = false;
        UnitType towerPilihan = tentukanJenisTower(rc);
        for (MapInfo petak : listPetak) {
            if (petak.hasRuin()) {
                MapLocation lokasiRuin = petak.getMapLocation();
                if (rc.isActionReady() && rc.canCompleteTowerPattern(towerPilihan, lokasiRuin)) {
                    rc.completeTowerPattern(towerPilihan, lokasiRuin);
                    break;
                }
                if (rc.isActionReady() && !aksiTerpakai && (rc.getPaint() - 5 > rc.getType().paintCapacity * 0.3)) {
                    MapInfo[] listPola = rc.senseNearbyMapInfos(lokasiRuin, 8);
                    for (MapInfo pola : listPola) {
                        if (pola.getMark() != PaintType.EMPTY && pola.getMark() != pola.getPaint()) {
                            boolean apkhSecondary = (pola.getMark() == PaintType.ALLY_SECONDARY);
                            if (rc.canAttack(pola.getMapLocation())) {
                                rc.attack(pola.getMapLocation(), apkhSecondary);
                                break;
                            }
                        }
                    }
                }
                if (rc.isActionReady() && !aksiTerpakai && rc.getPaint() - 25 > rc.getType().paintCapacity * 0.3) {
                    if (rc.canMarkTowerPattern(towerPilihan, lokasiRuin)) {
                        rc.markTowerPattern(towerPilihan, lokasiRuin);
                        break;
                    }
                }
            }
        }
        if (rc.isActionReady()) {
            MapLocation targetCat = null;
            for (MapInfo petak : listPetak) {
                if (rc.getLocation().distanceSquaredTo(petak.getMapLocation()) <= rc.getType().actionRadiusSquared) {
                    PaintType warnaPetak = petak.getPaint();
                    if (warnaPetak.isEnemy()) {
                        targetCat = petak.getMapLocation();
                        break;
                    }
                    else if (warnaPetak == PaintType.EMPTY && targetCat == null) {
                        targetCat = petak.getMapLocation();
                    }
                }
            }
            if (targetCat != null && rc.canAttack(targetCat)) {
                rc.attack(targetCat);
            }
        }
        if (rc.isMovementReady()) gerak(rc);
    }

    static void runMopper(RobotController rc) throws GameActionException {
        if (rc.getPaint() < rc.getType().paintCapacity * 0.5) {
            pergiRefill(rc);
        }
        if (rc.isActionReady()) {
            RobotInfo[] listMusuh = rc.senseNearbyRobots(5, rc.getTeam().opponent()); 
            if (listMusuh.length > 0) { 
                MapLocation lokasiSy = rc.getLocation();
                int targetNorth = 0;
                int targetSouth = 0;
                int targetEast = 0;
                int targetWest = 0;
                for (RobotInfo musuh : listMusuh) {
                    int dx = musuh.getLocation().x - lokasiSy.x;
                    int dy = musuh.getLocation().y - lokasiSy.y;
                    if (dy > 0 && dy <= 2 &&Math.abs(dx) <= 1) targetNorth++;
                    if (dy < 0 && dy >= -2 && Math.abs(dx) <= 1) targetSouth++;
                    if (dx > 0 && dx <= 2 && Math.abs(dy) <= 1) targetEast++;
                    if (dx < 0 && dx >= -2 && Math.abs(dy) <= 1) targetWest++;
                }
                int maxTarget = 0;
                Direction arahSwing = null;
                if (targetNorth > maxTarget && rc.canMopSwing(Direction.NORTH)) {
                    maxTarget = targetNorth;
                    arahSwing = Direction.NORTH;
                }
                if (targetSouth > maxTarget && rc.canMopSwing(Direction.SOUTH)) {
                    maxTarget = targetSouth;
                    arahSwing = Direction.SOUTH;
                }
                if (targetEast > maxTarget && rc.canMopSwing(Direction.EAST)) {
                    maxTarget = targetEast;
                    arahSwing = Direction.EAST;
                }
                if (targetWest >maxTarget && rc.canMopSwing(Direction.WEST)) {
                    maxTarget = targetWest;
                    arahSwing = Direction.WEST;
                }
                if (arahSwing != null && maxTarget > 0) {
                    rc.mopSwing(arahSwing);
                    return; 
                } else {
                    RobotInfo targetPukulan = null;
                    for (RobotInfo musuh : listMusuh) {
                        if (rc.canAttack(musuh.getLocation())) {
                            if (targetPukulan == null || musuh.getPaintAmount() < targetPukulan.getPaintAmount()) {
                                targetPukulan = musuh;
                            }
                        }
                    }
                    if (targetPukulan != null) {
                        rc.attack(targetPukulan.getLocation());
                        return;
                    }
                }
            }
            MapInfo[] listPetak = rc.senseNearbyMapInfos(2);
            for (MapInfo petak : listPetak) {
                if(petak.getPaint().isEnemy() && rc.canAttack(petak.getMapLocation())) {
                    rc.attack(petak.getMapLocation()); 
                    return;
                }
            }
            RobotInfo[] listKawan = rc.senseNearbyRobots(2, rc.getTeam());
            for (RobotInfo kawan : listKawan) {
                int catDibutuhkan = kawan.getType().paintCapacity - kawan.getPaintAmount();
                if (rc.getType().paintCapacity - catDibutuhkan > rc.getType().paintCapacity * 0.3) {
                    if (catDibutuhkan > 0 && rc.canTransferPaint(kawan.getLocation(), catDibutuhkan)) {
                        rc.transferPaint(kawan.getLocation(), catDibutuhkan);
                        return;
                    }
                }
            }
        }
        if (rc.isMovementReady()) gerak(rc);
    }

    static void runSplasher(RobotController rc) throws GameActionException {
        if (rc.getPaint() < rc.getType().paintCapacity * 0.5) {
            pergiRefill(rc);
        }
        if (rc.isActionReady() && rc.getPaint() - 50 >rc.getType().paintCapacity * 0.3) {
            MapInfo[] listPetak = rc.senseNearbyMapInfos(UnitType.SPLASHER.actionRadiusSquared);
            MapLocation target = null;
            int maksSkor = 0;

            for (MapInfo pusat : listPetak) {
                if (rc.canAttack(pusat.getMapLocation())) {
                    int skor = 0;
                    MapInfo[] areaCat = rc.senseNearbyMapInfos(pusat.getMapLocation(), 2);
                    for (MapInfo petakCat : areaCat) {
                        if (petakCat.getPaint() == PaintType.EMPTY || petakCat.getPaint().isEnemy()) {
                            skor++;
                        }
                        RobotInfo robotDiPetak= rc.senseRobotAtLocation(petakCat.getMapLocation());
                        boolean isAdaMenaraMusuh= (robotDiPetak != null 
                                                  && robotDiPetak.getTeam() == rc.getTeam().opponent() 
                                                  && robotDiPetak.getType().isTowerType());

                        if (isAdaMenaraMusuh) {
                            skor += 4;
                        } 
                        else if (petakCat.getPaint().isEnemy()) {
                            skor += 2; 
                        } 
                        else if (petakCat.getPaint() == PaintType.EMPTY) {
                            skor += 1;
                        }
                        if (petakCat.getMark() != PaintType.EMPTY) {
                            skor = 0;
                            break;
                        }
                    }
                    if (skor>maksSkor) {
                        maksSkor = skor;
                        target = pusat.getMapLocation();
                    }
                }
            }
            if (target != null) {
                rc.attack(target);
            }
        }
        if (rc.isMovementReady()) gerak(rc);
    }

    static void pergiRefill(RobotController rc) throws GameActionException {
        RobotInfo[] listKawan = rc.senseNearbyRobots(-1, rc.getTeam());
        RobotInfo towerTerdekat =null;
        MapLocation lokasiTower = null;

        for (RobotInfo kawan : listKawan) {
            if (kawan.type.isTowerType()) {
                towerTerdekat =kawan;
                lokasiTower = kawan.location;
                break;
            }
        }

        if (towerTerdekat != null) {
            Direction arahKeTower = rc.getLocation().directionTo(lokasiTower);
            if (rc.getLocation().distanceSquaredTo(lokasiTower) <= 2) {
                if (rc.isActionReady()) {
                    int catDibutuhkan = rc.getType().paintCapacity - rc.getPaint();
                    int batas = (int)(towerTerdekat.getType().paintCapacity * 0.4);
                    int catAvailable = towerTerdekat.getPaintAmount() - batas;
                    int catDiambil = Math.min(catDibutuhkan, catAvailable);
                    if (catDiambil > 0 && rc.canTransferPaint(lokasiTower, -catDiambil)) {
                        rc.transferPaint(lokasiTower, -catDiambil); 
                    }
                }
            } else if (rc.isMovementReady()) {
                cobaPergi(rc, arahKeTower);
            }
        }
    }

    static boolean cobaPergi(RobotController rc, Direction arah) throws GameActionException {
        if (!rc.isMovementReady() || arah == Direction.CENTER) return false;
        if (rc.canMove(arah)) { 
            rc.move(arah); return true; 
        }
        if (rc.canMove(arah.rotateRight())) { 
            rc.move(arah.rotateRight()); return true; 
        }
        if (rc.canMove(arah.rotateLeft())) { 
            rc.move(arah.rotateLeft()); return true; 
        }
        return false;
    }

    static void gerak(RobotController rc) throws GameActionException {
        if (!rc.isMovementReady()) return;
        MapLocation lokSay = rc.getLocation();
        for (Direction direk : directions) {
            MapLocation nextLok = lokSay.add(direk);
            if (rc.onTheMap(nextLok) && rc.canMove(direk)) {
                PaintType warnaPetak =rc.senseMapInfo(nextLok).getPaint();
                if (!warnaPetak.isAlly()) {
                    rc.move(direk);
                    return;
                }
            }
        }
        boolean dindingUtara = !rc.onTheMap(lokSay.add(Direction.NORTH));
        boolean dindingSelatan = !rc.onTheMap(lokSay.add(Direction.SOUTH));
        boolean dindingTimur = !rc.onTheMap(lokSay.add(Direction.EAST)); 
        boolean dindingBarat = !rc.onTheMap(lokSay.add(Direction.WEST));

        Direction arahPantulan = null;
        if (dindingUtara && dindingTimur) {
            arahPantulan = Direction.SOUTHWEST; 
        } else if (dindingUtara && dindingBarat) {
            arahPantulan = Direction.SOUTHEAST; 
        } else if (dindingSelatan && dindingTimur) {
            arahPantulan = Direction.NORTHWEST; 
        } else if (dindingSelatan && dindingBarat) {
            arahPantulan = Direction.NORTHEAST; 
        } else if (dindingUtara) {
            arahPantulan = Direction.SOUTH; 
        } else if (dindingSelatan) {
            arahPantulan = Direction.NORTH;
        } else if (dindingTimur) {
            arahPantulan = Direction.WEST; 
        } else if (dindingBarat) {
            arahPantulan = Direction.EAST; 
        }
        if (arahPantulan != null && rc.canMove(arahPantulan)) {
            rc.move(arahPantulan);
            return;
        }
        int startI =  rng.nextInt(8);
        for (int i = 0; i < 8; i++) {
            Direction direk = directions[( startI + i) % 8];
            if (rc.canMove(direk )) {
                rc.move(direk);
                return;
            }
        }
    }
}