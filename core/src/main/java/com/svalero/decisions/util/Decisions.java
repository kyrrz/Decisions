package com.svalero.decisions.util;

public class Decisions {

    public enum GameState {
        MENU,
        PLAYING,
        PAUSED,
        DOMAIN_EXPANSION,
        SLASH_WARNING,
        VICTORY,
        GAME_OVER
    }

    public enum AttackType {
        RED,
        BLUE,
        PURPLE
    }

    public enum PlayerState {
        IDLE,
        RUNNING,
        JUMPING,
        ATTACKING,
        HURT,
        DEAD
    }

    public enum EnemyState {
        PATROL,
        CHASE,
        SHOOT,
        HURT,
        DEAD,
        TELEPORT_START,
        TELEPORT_END,
        STAB,
        SLASH_WINDUP,
        SLASH_ACTIVE,
        SPIRIT_BOMB
    }

    public enum EnemyType{
        TOJI,
        SUKUNA,
        SPIRIT
    }

    public enum Direction {
        LEFT, RIGHT
    }
}
