package gravity_changer.config;

/**
 * Plain configuration holder for the ported gravity engine.
 * <p>
 * The original Gravity Changer used Cloth Config / AutoConfig for an in-game GUI.
 * For this slimmed-down port we drop that dependency and just expose the same
 * fields with sensible defaults. Values can be tweaked in code if desired.
 */
public class GravityChangerConfig {
    /** How long (in milliseconds) the smooth camera rotation animation takes when gravity flips. */
    public int rotationTime = 500;

    /** If true, velocity is conserved relative to the world (instead of rotating with gravity). */
    public boolean worldVelocity = false;

    /** Global multiplier applied to gravity strength. */
    public double gravityStrengthMultiplier = 1.0;

    /** Reset a player's gravity to DOWN when they respawn. */
    public boolean resetGravityOnRespawn = true;

    /** Apply void damage when above the world while in non-down gravity. */
    public boolean voidDamageAboveWorld = true;

    /** Apply void damage when falling too far horizontally. */
    public boolean voidDamageOnHorizontalFallTooFar = true;

    /** Nudge the entity out of blocks after a gravity change to avoid suffocation. */
    public boolean adjustPositionAfterChangingGravity = true;
}
