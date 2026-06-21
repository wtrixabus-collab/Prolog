package ru.valkris.prolog.api;

import java.util.Arrays;
import java.util.List;

/**
 * Состояния игрока в прологе (Глава 1).
 * Используй этот enum вместо строк "START", "GO_TO_ELDER" и т.д.
 */
public enum PrologPhase {

    NONE("NONE"),
    START("START"),
    GO_TO_ELDER("GO_TO_ELDER"),
    WAIT_POTION("WAIT_POTION"),
    EXPLORE("EXPLORE"),
    DIG("DIG"),
    HAS_PICKAXE("HAS_PICKAXE"),
    MINE_CRYSTALS("MINE_CRYSTALS"),
    CRYSTALS_COLLECTED("CRYSTALS_COLLECTED"),
    GIVE_CRYSTALS("GIVE_CRYSTALS"),
    HAS_DYNAMITE("HAS_DYNAMITE"),
    COMPLETED("COMPLETED"),
    JAIL("JAIL"),
    ROULETTE("ROULETTE");  // для диалога обмана

    private final String key;

    PrologPhase(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static PrologPhase fromString(String value) {
        if (value == null) return NONE;
        String upper = value.toUpperCase();
        for (PrologPhase phase : values()) {
            if (phase.key.equals(upper) || phase.name().equals(upper)) {
                return phase;
            }
        }
        return NONE;
    }

    public static List<PrologPhase> getActivePhases() {
        return Arrays.asList(START, GO_TO_ELDER, WAIT_POTION, EXPLORE, DIG, HAS_PICKAXE, 
                MINE_CRYSTALS, CRYSTALS_COLLECTED, GIVE_CRYSTALS, HAS_DYNAMITE);
    }
}
