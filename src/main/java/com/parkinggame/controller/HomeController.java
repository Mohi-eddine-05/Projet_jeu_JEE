package com.parkinggame.controller;

import com.parkinggame.service.LevelService;
import com.parkinggame.service.PlayerService;
import com.parkinggame.service.SavedGameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class HomeController {

    private static final String RESOURCE_VERSION = Long.toString(System.currentTimeMillis());
    private static final String SESSION_PLAYER = "currentPlayerName";

    private final LevelService levelService;
    private final PlayerService playerService;
    private final SavedGameService savedGameService;

    public HomeController(LevelService levelService, PlayerService playerService, SavedGameService savedGameService) {
        this.levelService = levelService;
        this.playerService = playerService;
        this.savedGameService = savedGameService;
    }

    @ModelAttribute("resourceVersion")
    public String resourceVersion() {
        return RESOURCE_VERSION;
    }

    @GetMapping("/")
    public String login(HttpSession session, Model model) {
        String playerName = (String) session.getAttribute(SESSION_PLAYER);
        if (playerName != null && !playerName.isBlank()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("playerName", "");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        String playerName = (String) session.getAttribute(SESSION_PLAYER);
        if (playerName == null || playerName.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Connecte-toi d'abord pour acceder au tableau de bord.");
            return "redirect:/";
        }
        model.addAttribute("playerProfile", playerService.findByPlayerName(playerName));
        model.addAttribute("levels", levelService.getLevels());
        model.addAttribute("savedGames", savedGameService.listSavedGames(playerName));
        model.addAttribute("databaseAvailable", savedGameService.isDatabaseAvailable());
        model.addAttribute("playerName", playerName);
        return "home";
    }

    @PostMapping("/login")
    public String login(@RequestParam("playerName") String playerName,
                        @RequestParam("password") String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            String authenticatedPlayer = playerService.authenticateOrRegister(playerName, password).getPlayerName();
            session.setAttribute(SESSION_PLAYER, authenticatedPlayer);
            redirectAttributes.addFlashAttribute("successMessage", "Bienvenue " + authenticatedPlayer + ".");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute(SESSION_PLAYER);
        session.removeAttribute("currentGame");
        redirectAttributes.addFlashAttribute("successMessage", "Tu as ete deconnecte.");
        return "redirect:/";
    }
}
