package com.iridium.iridiumteams.enhancements;

import com.iridium.iridiumcore.Item;
import lombok.NoArgsConstructor;

import java.util.Map;

@NoArgsConstructor
public class Enhancement<T extends EnhancementData> {
    public boolean enabled;
    public EnhancementType type;
    public Item item;
    public Map<Integer, T> levels;
    public long boosterDurationInMinutes = 60;

    public Enhancement(boolean enabled, EnhancementType type, Item item, Map<Integer, T> levels) {
        this.enabled = enabled;
        this.type = type;
        this.item = item;
        this.levels = levels;
    }

}