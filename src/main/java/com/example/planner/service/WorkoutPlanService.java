package com.example.planner.service;

import com.example.planner.model.Exercise;
import com.example.planner.model.PlanItem;
import com.example.planner.model.WorkoutPlan;
import com.example.planner.repository.ExerciseRepository;
import com.example.planner.repository.WorkoutPlanRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkoutPlanService {

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    public List<WorkoutPlan> getAllPlans() {
        return workoutPlanRepository.findAll();
    }

    public WorkoutPlan getPlanById(Long id) {
        return workoutPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));
    }

    @Transactional
    public WorkoutPlan createPlan(WorkoutPlan workoutPlan) {
        for (PlanItem item : workoutPlan.getPlanItems()) {
            // Ensure the exercise exists
            Exercise exercise = exerciseRepository.findById(item.getExercise().getId())
                    .orElseThrow(() -> new RuntimeException("Exercise not found with id: " + item.getExercise().getId()));
            item.setExercise(exercise);
            item.setWorkoutPlan(workoutPlan);
        }
        return workoutPlanRepository.save(workoutPlan);
    }

    @Transactional
    public void deletePlan(Long id) {
        if (!workoutPlanRepository.existsById(id)) {
            throw new RuntimeException("Plan not found with id: " + id);
        }
        workoutPlanRepository.deleteById(id);
    }

    @Transactional
    public WorkoutPlan updatePlan(Long id, WorkoutPlan workoutPlanDetails) {
        WorkoutPlan existingPlan = getPlanById(id);
        
        existingPlan.setPlanName(workoutPlanDetails.getPlanName());
        existingPlan.setDescription(workoutPlanDetails.getDescription());
        
        // Simple strategy: Clear old items and add the new ones
        existingPlan.getPlanItems().clear();
        
        for (PlanItem item : workoutPlanDetails.getPlanItems()) {
            Exercise exercise = exerciseRepository.findById(item.getExercise().getId())
                    .orElseThrow(() -> new RuntimeException("Exercise not found with id: " + item.getExercise().getId()));
            item.setExercise(exercise);
            item.setWorkoutPlan(existingPlan); // Relink to the existing plan
            existingPlan.getPlanItems().add(item);
        }

        return workoutPlanRepository.save(existingPlan);
    }
}
