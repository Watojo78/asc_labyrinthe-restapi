package com.gilles.labyrinthe.commons.queries;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.PageRequest;

@Getter
@Setter
public class PagedQuery {
    private int size = 10;
    private int page = 0;


    public PageRequest toPageRequest() {
        return PageRequest.of(page, size);
    }
}
