package com.parkinggame.controller;

import com.parkinggame.model.Direction;
import com.parkinggame.model.GameState;
import com.parkinggame.service.GameService;
import com.parkinggame.service.PlayerService;
import com.parkinggame.service.SavedGameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class GameController {

    private static final String SESSION_GAME = "currentGame";
    private static final String SESSION_PLAYER = "currentPlayerName";
    private static final String RESOURCE_VERSION = Long.toString(System.currentTimeMillis());

    private final GameService gameService;
    private final PlayerService playerService;
    private final SavedGameService savedGameService;

    public GameController(GameService gameService, PlayerService playerService, SavedGameService savedGameService) {
        this.gameService = gameService;
        this.playerService = playerService;
        this.savedGameService = savedGameService;
    }

    @ModelAttribute("resourceVersion")
    public String resourceVersion() {
        return RESOURCE_VERSION;
    }

    @PostMapping("/game/start")
    public String startGame(@RequestParam("levelId") int levelId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        String playerName = (String) session.getAttribute(SESSION_PLAYER);
        if (playerName == null || playerName.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Connecte-toi d'abord pour lancer une partie.");
            return "redirect:/";
        }

        var playerProfile = playerService.findByPlayerName(playerName);
        int playerLevel = playerProfile == null ? 1 : playerProfile.getPlayerLevel();
        session.setAttribute(SESSION_GAME, gameService.createNewGame(levelId, playerName, playerLevel));
        return "redirect:/game";
    }

    @GetMapping("/game")
    public String game(HttpSession session, Model model) {
        String playerName = (String) session.getAttribute(SESSION_PLAYER);
        if (playerName == null || playerName.isBlank()) {
            return "redirect:/";
        }
        GameState gameState = (GameState) session.getAttribute(SESSION_GAME);
        if (gameState == null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("game", gameState);
        model.addAttribute("selectedVehicle", gameState.getSelectedVehicle());
        return "game";
    }

    @PostMapping("/game/select")
    public String selectVehicle(@RequestParam("vehicleId") String vehicleId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        GameState gameState = (GameState) session.getAttribute(SESSION_GAME);
        if (gameState == null) {
            return "redirect:/dashboard";
        }
        if (gameState.isCompleted()) {
            return "redirect:/game";
        }
        if (gameState.findVehicle(vehicleId) == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vehicule introuvable.");
            return "redirect:/game";
        }

        gameState.setSelectedVehicleId(vehicleId);
        return "redirect:/game";
    }

    @PostMapping("/game/move")
    public String moveVehicle(@RequestParam("vehicleId") String vehicleId,
                              @RequestParam("direction") Direction direction,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        GameState gameState = (GameState) session.getAttribute(SESSION_GAME);
        if (gameState == null) {
            return "redirect:/dashboard";
        }
        if (gameState.findVehicle(vehicleId) == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selectionne d'abord un vehicule valide.");
            return "redirect:/game";
        }

        boolean moved = gameService.move(gameState, vehicleId, direction);
        if (!moved && !gameState.isCompleted()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Deplacement impossible pour ce vehicule.");
        } else if (gameState.isCompleted()) {
            if (!gameState.isCompletionProcessed()) {
                var updatedProfile = playerService.registerVictory(gameState.getPlayerName(), gameState.getScore());
                gameState.setPlayerLevel(updatedProfile.getPlayerLevel());
                gameState.setCompletionProcessed(true);
            }
            if (gameState.getSourceSaveId() != null) {
                savedGameService.deleteSave(gameState.getSourceSaveId(), gameState.getPlayerName());
                gameState.setSourceSaveId(null);
            }
            redirectAttributes.addFlashAttribute("successMessage", "Bravo " + gameState.getPlayerName() + " ! La voiture rouge a atteint la sortie.");
        }
        return "redirect:/game";
    }

    @PostMapping("/game/save")
    public String saveGame(HttpSession session,
                           RedirectAttributes redirectAttributes) {
        GameState gameState = (GameState) session.getAttribute(SESSION_GAME);
        if (gameState == null) {
            return "redirect:/dashboard";
        }

        try {
            Long saveId = savedGameService.saveGame(gameState);
            redirectAttributes.addFlashAttribute("successMessage", "Partie sauvegardee pour " + gameState.getPlayerName() + " avec l'identifiant #" + saveId + ".");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/game";
    }

    @GetMapping("/game/load/{id}")
    public String loadGame(@PathVariable("id") Long id,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            String playerName = (String) session.getAttribute(SESSION_PLAYER);
            if (playerName == null || playerName.isBlank()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Connecte-toi d'abord pour acceder a tes sauvegardes.");
                return "redirect:/";
            }

            GameState loadedGame = savedGameService.loadGame(id, playerName);
            var playerProfile = playerService.findByPlayerName(loadedGame.getPlayerName());
            if (playerProfile != null) {
                loadedGame.setPlayerLevel(playerProfile.getPlayerLevel());
            }
            session.setAttribute(SESSION_PLAYER, loadedGame.getPlayerName());
            session.setAttribute(SESSION_GAME, loadedGame);
            redirectAttributes.addFlashAttribute("successMessage", "Sauvegarde chargee avec succes pour " + loadedGame.getPlayerName() + ".");
            return "redirect:/game";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/game/reset")
    public String resetGame(HttpSession session) {
        GameState gameState = (GameState) session.getAttribute(SESSION_GAME);
        if (gameState == null) {
            return "redirect:/dashboard";
        }
        session.setAttribute(SESSION_GAME, gameService.createNewGame(gameState.getLevelId(), gameState.getPlayerName(), gameState.getPlayerLevel()));
        return "redirect:/game";
    }
}
