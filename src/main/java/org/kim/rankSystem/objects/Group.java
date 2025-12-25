package org.kim.rankSystem.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Group {
    int id;
    String name;
    String prefix;
    int priority;
    List<String> permissions = new ArrayList<>();
}
