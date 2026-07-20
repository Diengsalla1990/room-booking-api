package com.example.booking.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record PageResponse <T>(
	    List<T> content,       // les données de la page courante
	    int page,              // numéro de la page courante (commence à 0)
	    int size,              // nombre d'éléments par page
	    long totalElements,    // nombre total d'éléments
	    int totalPages,        // nombre total de pages
	    boolean last           // est-ce la dernière page ?
	) {
	    // Constructeur pratique qui prend un Page<T> Spring directement
	    public static <T> PageResponse<T> from(Page<T> page) {
	        return new PageResponse<>(
	            page.getContent(),
	            page.getNumber(),
	            page.getSize(),
	            page.getTotalElements(),
	            page.getTotalPages(),
	            page.isLast()
	        );
	    }
}
