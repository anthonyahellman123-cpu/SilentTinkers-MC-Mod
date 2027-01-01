package com.anthonyahellman.silenttinkers.odm.item;

/** Bounded per-material engineering stats. Iron is the original controller's baseline.
 * No weight or global player-movement attribute is applied by these values. */
public record OdmMaterialStats(int durability, int armor, double toughness,
                               double range, double force, double reel, double speed,
                               int steamCapacity, double efficiency, double movementBonus,
                               double accelerationBonus) {
    public static final OdmMaterialStats IRON = new OdmMaterialStats(288, 5, 1, 64, 1, 1, 3.8,
            4000, 1, 0, 0);
    public static final OdmMaterialStats WOOD = new OdmMaterialStats(60, 1, 0, 12, .25, .35, .75,
            500, .4, 0, 0);
    public static final OdmMaterialStats DIAMOND = new OdmMaterialStats(1200, 8, 2, 80, 1.4, 1.2, 4.25,
            8000, 1.1, 0, 0);

    public OdmMaterialStats {
        durability = Math.max(1, Math.min(100000, durability));
        armor = Math.max(0, Math.min(40, armor));
        toughness = clamp(toughness, 0, 30);
        range = clamp(range, 4, 128);
        force = clamp(force, .1, 2.5);
        reel = clamp(reel, .1, 2.5);
        speed = clamp(speed, .3, 5.5);
        steamCapacity = Math.max(100, Math.min(64000, steamCapacity));
        efficiency = clamp(efficiency, .25, 3);
        movementBonus = clamp(movementBonus, -.25, .5);
        accelerationBonus = clamp(accelerationBonus, 0, .5);
    }

    public static double clamp(double value, double min, double max) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }

    /** Gentle nonlinear scaling retains a place for specialist materials. */
    public static OdmMaterialStats fromGear(double durability, double armor, double toughness,
                                            double projectileSpeed, int light, int heavy, int accelerate) {
        double strength = clamp(Math.sqrt(Math.max(1, durability) / 250.0), .3, 6);
        double bonus = .005 * (Math.min(5, Math.max(0, light)) - Math.min(5, Math.max(0, heavy)));
        double acceleration = .005 * Math.min(5, Math.max(0, accelerate));
        return new OdmMaterialStats((int) Math.round(clamp(durability * 1.152, 50, 100000)),
                (int) Math.round(clamp(armor * .40, 0, 40)), toughness / 4,
                64 + 16 * Math.log(strength), strength < 1 ? strength : 1 + .22 * Math.log(strength),
                1 + .15 * Math.log(strength) + .5 * (projectileSpeed - 1),
                3.8 + .45 * Math.log(strength), (int) Math.round(4000 * strength),
                1 + .18 * Math.log(strength), bonus, acceleration);
    }

    /** Half the source movement bonus, averaged rather than multiplied across parts. */
    public static double combineMovement(double base, double averageBonus) {
        return clamp(base * (1 + averageBonus), .3, 6);
    }

    public static int boostCost(double efficiency) {
        return Math.max(1, (int) Math.ceil(8 / clamp(efficiency, .25, 3)));
    }

    /** Allocate the pooled charge proportionally for a removed tank. Rounding
     * is deterministic and the unallocated remainder stays in the equipped tank. */
    public static int removedTankFuel(int fuel, int removedCapacity, int otherCapacity) {
        if (removedCapacity <= 0 || otherCapacity <= 0) return 0;
        long total = (long) removedCapacity + otherCapacity;
        long bounded = Math.max(0, Math.min(total, fuel));
        return (int) (bounded * removedCapacity / total);
    }

    public static int addWear(int current, int amount, int durability) {
        long bounded = Math.max(0, Math.min(durability, current));
        return (int) Math.min(Math.max(0, durability), bounded + Math.max(0L, amount));
    }

    public static int acceptedFuel(int capacity, int fuel, long offered) {
        return (int) Math.min(Math.max(0L, offered), Math.max(0L, (long) capacity - Math.max(0, fuel)));
    }

    public static int transferableFuel(int donorFuel, int receiverFuel, int receiverCapacity) {
        return Math.min(Math.max(0, donorFuel), Math.max(0, receiverCapacity - receiverFuel));
    }
}
