package top.kzre.negame.world.domain.model;

import lombok.Data;

@Data
public class Prop implements PropInterface {
    private PropStrategy strategy;
}
