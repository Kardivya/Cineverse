package com.cineverse.movie.service;

import com.cineverse.movie.entity.Movie;
import com.cineverse.movie.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private WebClient webClient;

    @Value("${review.service.url}")
    private String reviewServiceUrl;

    public List<Movie> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        for (Movie movie : movies) {
            movie.setReviews(fetchReviewsForMovie(movie.getId()));
        }
        return movies;
    }

    public Page<Movie> getMoviesPaginated(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Movie> moviePage = movieRepository.findAll(pageable);
        moviePage.forEach(movie -> movie.setReviews(fetchReviewsForMovie(movie.getId())));
        return moviePage;
    }

    public Optional<Movie> getMovieById(String id) {
        Optional<Movie> movieOpt = movieRepository.findById(id);
        movieOpt.ifPresent(movie -> movie.setReviews(fetchReviewsForMovie(movie.getId())));
        return movieOpt;
    }

    public Movie addMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    public Movie updateMovie(String id, Movie updatedMovie) {
        return movieRepository.findById(id).map(movie -> {
            movie.setTitle(updatedMovie.getTitle());
            movie.setGenre(updatedMovie.getGenre());
            movie.setYear(updatedMovie.getYear());
            movie.setRating(updatedMovie.getRating());
            movie.setImage(updatedMovie.getImage());
            movie.setOverview(updatedMovie.getOverview());
            return movieRepository.save(movie);
        }).orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
    }

    public void deleteMovie(String id) {
        movieRepository.deleteById(id);
    }

    public List<Movie> searchByTitle(String title) {
        List<Movie> movies = movieRepository.findByTitleContainingIgnoreCase(title);
        for (Movie movie : movies) {
            movie.setReviews(fetchReviewsForMovie(movie.getId()));
        }
        return movies;
    }

    public List<Movie> searchByGenre(String genre) {
        List<Movie> movies = movieRepository.findByGenreContainingIgnoreCase(genre);
        for (Movie movie : movies) {
            movie.setReviews(fetchReviewsForMovie(movie.getId()));
        }
        return movies;
    }

    public List<Movie> searchByRating(Double rating) {
        List<Movie> movies = movieRepository.findByRatingGreaterThanEqual(rating);
        for (Movie movie : movies) {
            movie.setReviews(fetchReviewsForMovie(movie.getId()));
        }
        return movies;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchReviewsForMovie(String movieId) {
        try {
            String url = reviewServiceUrl + "/api/reviews?movieId=" + movieId;
            List<?> response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();
            if (response != null) {
                return (List<Map<String, Object>>) response;
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch reviews for movie " + movieId + " using WebClient: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public void initDefaultMovies() {
        if (movieRepository.count() == 0) {
            movieRepository.save(new Movie("100000000000000000000001", "Dune: Part Two", "Sci-Fi", 2024, 8.6, 
                "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
                "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family. Faced with choices between the love of his life and the fate of the universe, he endeavors to prevent a terrible future.",
                new ArrayList<>()));

            movieRepository.save(new Movie("100000000000000000000002", "Oppenheimer", "Drama", 2023, 8.9, 
                "https://images.unsplash.com/photo-1440404653325-ab127d49abc1?w=600&auto=format&fit=crop&q=80",
                "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb, tracking his rise and the subsequent political fallout.",
                new ArrayList<>()));

            movieRepository.save(new Movie("100000000000000000000003", "Spider-Man: Across the Spider-Verse", "Action", 2023, 8.7, 
                "https://images.unsplash.com/photo-1635805737707-575885ab0820?w=600&auto=format&fit=crop&q=80",
                "Miles Morales catapults across the Multiverse, where he encounters a team of Spider-People charged with protecting its very existence. When the heroes clash, Miles must redefine what it means to be a hero.",
                new ArrayList<>()));

            movieRepository.save(new Movie("100000000000000000000004", "Parasite", "Thriller", 2019, 8.6, 
                "https://images.unsplash.com/photo-1509281373149-e957c6296406?w=600&auto=format&fit=crop&q=80",
                "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
                new ArrayList<>()));

            movieRepository.save(new Movie("100000000000000000000005", "Mad Max: Fury Road", "Action", 2015, 8.1, 
                "https://images.unsplash.com/photo-1552820728-8b83bb6b773f?w=600&auto=format&fit=crop&q=80",
                "In a post-apocalyptic wasteland, a woman rebels against a tyrannical ruler in search for her homeland with the aid of a group of female prisoners, a psychotic worshiper, and a drifter named Max.",
                new ArrayList<>()));

            movieRepository.save(new Movie("100000000000000000000006", "Whiplash", "Drama", 2014, 8.5, 
                "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=600&auto=format&fit=crop&q=80",
                "A promising young drummer enrolls at a cut-throat music conservatory where his dreams of greatness are mentored by an instructor who will stop at nothing to realize a student's potential.",
                new ArrayList<>()));
        }
    }
}
