package icu.lyt0628.qs.api.builder;

import icu.lyt0628.physics.api.math.Vector2;


public record GenericCharacterMoveCommandData(Vector2 moveDir,
                                              boolean run) {
}
