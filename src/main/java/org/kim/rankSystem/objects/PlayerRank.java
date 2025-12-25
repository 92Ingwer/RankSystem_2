package org.kim.rankSystem.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
@Setter

public class PlayerRank {
    private Group group;
    private LocalDateTime expirationDate;
    private List<String> additionalPermissions;
    private String name;
    public PlayerRank(Group group, LocalDateTime expirationDate, List<String> additionalPermissions) {
        this.group = group;
        this.expirationDate = expirationDate;
        this.additionalPermissions = additionalPermissions;
    }
}
