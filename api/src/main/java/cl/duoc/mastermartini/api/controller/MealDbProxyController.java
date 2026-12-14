package cl.duoc.mastermartini.api.controller;

import cl.duoc.mastermartini.api.service.MealDbProxyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/meal")
public class MealDbProxyController {

    private final MealDbProxyService mealDbProxyService;

    public MealDbProxyController(MealDbProxyService mealDbProxyService) {
        this.mealDbProxyService = mealDbProxyService;
    }

    @GetMapping("/search")
    public Map<String, Object> searchByName(@RequestParam("s") String name) {
        return mealDbProxyService.searchByName(name);
    }

    @GetMapping("/categories")
    public Map<String, Object> getCategories() {
        return mealDbProxyService.getCategories();
    }

    @GetMapping("/filter")
    public Map<String, Object> filterByCategory(@RequestParam("c") String category) {
        return mealDbProxyService.filterByCategory(category);
    }

    @GetMapping("/random")
    public Map<String, Object> getRandomMeal() {
        return mealDbProxyService.getRandomMeal();
    }

    @GetMapping("/lookup")
    public Map<String, Object> lookupById(@RequestParam("i") String id) {
        return mealDbProxyService.lookupById(id);
    }
}
