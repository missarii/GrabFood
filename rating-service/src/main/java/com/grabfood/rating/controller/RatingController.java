package com.grabfood.rating.controller;

import com.grabfood.rating.domain.Rating;
import com.grabfood.rating.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ratings")
public class RatingController {

    @Autowired
    private RatingRepository ratingRepository;

    @PostMapping
