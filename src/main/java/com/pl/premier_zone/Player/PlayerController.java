package com.pl.premier_zone.Player;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(path = "api/v1/player")
public class PlayerController
{
    private final PlayerService playerService;

    @Autowired
    public PlayerController(PlayerService playerService)
    {
        this.playerService = playerService;
    }

    @GetMapping
    public List<Player> getPlayers(
            @RequestParam(required = false) String team,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String nation
            ){
        if(team != null && position != null)
        {
            return playerService.getPlayersByTeamAndPosition(team, position);
        }
        else if(team != null)
        {
            return playerService.getPlayersFromTeam(team);
        }
        else if(name != null)
        {
            return playerService.getPlayersByName(name);
        }
        else if(nation != null)
        {
            return playerService.getPlayersByNation(nation);
        }else{
            return playerService.getPlayers();
        }
    }

    @PostMapping
    public ResponseEntity<?> addPlayer(@RequestBody Player player)
    {
        try
        {
            Player createdPlayer = playerService.addPlayer(player);
            return new ResponseEntity<>(createdPlayer, HttpStatus.CREATED);
        }
        catch(IllegalStateException exception)
        {
            return new ResponseEntity<>(exception.getMessage(), HttpStatus.CONFLICT);
        }
        catch(IllegalArgumentException exception)
        {
            return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping
    public ResponseEntity<Player> updatePlayer(@RequestBody Player player)
    {
        Player resultPlayer = playerService.updatePlayer(player);

        if(resultPlayer != null)
        {
            return new ResponseEntity<>(resultPlayer, HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{playerName}")
    public ResponseEntity<String> deletePlayer(@PathVariable String playerName)
    {
        try
        {
            playerService.deletePlayer(playerName);
            return new ResponseEntity<>("Player Deleted Successfully",HttpStatus.OK);
        }
        catch(IllegalStateException exception)
        {
            return new ResponseEntity<>(exception.getMessage(),HttpStatus.NOT_FOUND);
        }
    }
}
