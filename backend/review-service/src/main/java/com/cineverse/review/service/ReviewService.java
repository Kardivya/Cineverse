package com.cineverse.review.service;

import com.cineverse.review.entity.Review;
import com.cineverse.review.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> getReviewsByMovieId(String movieId) {
        return reviewRepository.findByMovieId(movieId);
    }

    public Review addReview(Review review) {
        return reviewRepository.save(review);
    }

    public void initDefaultReviews() {
        if (reviewRepository.count() == 0) {
            // Movie 1: Dune: Part Two
            reviewRepository.save(new Review(null, "100000000000000000000001", "Alice Smith", 5, "An absolute visual marvel. Denis Villeneuve has created a sci-fi masterpiece for the ages!"));
            reviewRepository.save(new Review(null, "100000000000000000000001", "Bob Jones", 5, "The sound design and Hans Zimmer's score are out of this world. Must watch in IMAX."));
            
            // Movie 2: Oppenheimer
            reviewRepository.save(new Review(null, "100000000000000000000002", "Charlie Brown", 5, "Cillian Murphy gives the performance of a lifetime. A gripping and intense historical drama."));
            
            // Movie 3: Spider-Man: Across the Spider-Verse
            reviewRepository.save(new Review(null, "100000000000000000000003", "David Miller", 5, "Every single frame is a work of art. The animation styles and storytelling are groundbreaking."));
            
            // Movie 4: Parasite
            reviewRepository.save(new Review(null, "100000000000000000000004", "Emma Watson", 5, "Brilliant social satire that morphs into a thriller. Completely deserves its historical Oscar win."));
            
            // Movie 5: Mad Max: Fury Road
            reviewRepository.save(new Review(null, "100000000000000000000005", "Frank Castle", 5, "A masterclass in action cinema. Incredible practical effects and non-stop momentum."));
            
            // Movie 6: Whiplash
            reviewRepository.save(new Review(null, "100000000000000000000006", "Grace Hopper", 5, "Intense, electrifying, and beautifully paced. J.K. Simmons is absolutely terrifying and amazing."));
        }
    }
}
