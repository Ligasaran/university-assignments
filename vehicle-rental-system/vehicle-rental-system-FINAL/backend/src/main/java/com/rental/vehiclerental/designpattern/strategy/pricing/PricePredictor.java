package com.rental.vehiclerental.designpattern.strategy.pricing;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * ============================================================
 *  DESIGN PATTERN : STRATEGY (Behavioral) - the Context
 *  Owner          : Ishki M A (IT25103555)
 *  Function       : AI Recommendation and Prediction
 * ============================================================
 *
 * Problem it solves:
 *   AiController used to hard-code each pricing formula inline (predictedA,
 *   predictedB ...). Comparing a new formula meant rewriting the comparison
 *   loop, and the "strategies" only existed as text labels.
 *
 * Solution:
 *   Each formula is its own class implementing PricePredictionStrategy.
 *   PricePredictor (the context) holds one strategy and delegates to it;
 *   setStrategy() swaps the algorithm at runtime. The model-comparison
 *   endpoint simply loops over the strategies, swapping each one in and
 *   measuring its Mean Absolute Error.
 */
public class PricePredictor {

    private PricePredictionStrategy strategy;

    public PricePredictor(PricePredictionStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PricePredictionStrategy strategy) {
        this.strategy = strategy;
    }

    public PricePredictionStrategy getStrategy() {
        return strategy;
    }

    public double predict(Vehicle vehicle, long days, List<Booking> completedHistory) {
        return strategy.predictTotal(vehicle, days, completedHistory);
    }
}
