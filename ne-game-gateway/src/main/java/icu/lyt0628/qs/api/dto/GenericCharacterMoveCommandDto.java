package icu.lyt0628.qs.api.dto;

import icu.lyt0628.physics.api.math.Vector2Interface;


public record GenericCharacterMoveCommandDto(Vector2Interface moveDir,
                                             boolean run,
                                             String selfId) {
}
