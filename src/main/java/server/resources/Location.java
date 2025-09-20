package server.resources;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import java.io.Serializable;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class Location implements Serializable {
    private Long x; //Поле не может быть null
    private double y;
    private Long z; //Поле не может быть null
    private String name; //Поле может быть null
}
