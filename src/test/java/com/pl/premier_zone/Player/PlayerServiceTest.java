package com.pl.premier_zone.Player;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest
{
    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerService playerService;

    //Test If Add Player
    @Test
    void shouldAddPlayerSuccessfully()
    {

        // Arrange
        Player player = new Player(
                "Erling Haaland",
                "Norway",
                "FW",
                25,
                30,
                28,
                2400.0,
                22.0,
                5.0,
                3.0,
                2.0,
                0.0,
                20.0,
                4.0,
                "Manchester City"
        );

        when(playerRepository.existsById("Erling Haaland"))
                .thenReturn(false);

        when(playerRepository.save(player))
                .thenReturn(player);

        // Act
        Player result = playerService.addPlayer(player);

        // Assert
        assertNotNull(result);

        assertEquals("Erling Haaland", result.getName());

        assertEquals("Manchester City", result.getTeam());

        verify(playerRepository, times(1))
                .existsById("Erling Haaland");

        verify(playerRepository, times(1))
                .save(player);
    }


    //Test if Duplicate player
    @Test
    void shouldThrowExceptionWhenPlayerAlreadyExists() {

        // 1. Create a player
        Player player = new Player("Erling Haaland");

        // 2. Tell Mockito that this player already exists
        when(playerRepository.existsById("Erling Haaland"))
                .thenReturn(true);

        // 3. Check whether the expected exception is thrown
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> playerService.addPlayer(player)
        );

        // 4. Check the exception message
        assertEquals(
                "Player with name \"Erling Haaland\" already exists",
                exception.getMessage()
        );

        // 5. Verify that save() was never called
        verify(playerRepository, never()).save(any(Player.class));
    }

    //Reject an empty player name
    @Test
    void shouldThrowExceptionWhenPlayerNameIsBlank() {

        // Create player with blank name
        Player player = new Player(" ");

        // Check expected exception
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> playerService.addPlayer(player)
        );

        // Check exception message
        assertEquals(
                "Player name is required",
                exception.getMessage()
        );

        // Verify database methods are not called
        verify(playerRepository, never()).existsById(anyString());
        verify(playerRepository, never()).save(any(Player.class));
    }

    //Update An Existing Player
    @Test
    void shouldUpdatePlayerSuccessfully() {

        // 1. Create existing player
        Player existingPlayer = new Player("Erling Haaland");

        // 2. Create updated player details
        Player updatedPlayer = new Player("Erling Haaland");
        updatedPlayer.setTeam("Real Madrid");
        updatedPlayer.setPosition("MF");
        updatedPlayer.setNation("England");

        // 3. Tell Mockito that the player exists
        when(playerRepository.findByName("Erling Haaland"))
                .thenReturn(Optional.of(existingPlayer));

        // 4. Tell Mockito to return the updated player when saved
        when(playerRepository.save(existingPlayer))
                .thenReturn(existingPlayer);

        // 5. Call update method
        Player result = playerService.updatePlayer(updatedPlayer);

        // 6. Verify updated details
        assertNotNull(result);
        assertEquals("Real Madrid", result.getTeam());
        assertEquals("MF", result.getPosition());
        assertEquals("England", result.getNation());

        // 7. Verify save was called
        verify(playerRepository, times(1)).save(existingPlayer);
    }

    //Update A Player That Doesn't Exist
    @Test
    void shouldReturnNullWhenPlayerDoesNotExist()
    {
        // 1. Create player details
        Player updatedPlayer = new Player("Unknown Player");

        // 2. Tell Mockito that the player does not exist
        when(playerRepository.findByName("Unknown Player"))
                .thenReturn(Optional.empty());

        // 3. Call update method
        Player result = playerService.updatePlayer(updatedPlayer);

        // 4. Verify result is null
        assertNull(result);

        // 5. Verify save was never called
        verify(playerRepository, never()).save(any(Player.class));
    }

    //Delete Player
    @Test
    void shouldDeletePlayerSuccessfully() {

        // 1. Tell Mockito that the player exists
        when(playerRepository.existsById("Erling Haaland"))
                .thenReturn(true);

        // 2. Call delete method
        playerService.deletePlayer("Erling Haaland");

        // 3. Verify that the player was deleted
        verify(playerRepository, times(1))
                .deleteById("Erling Haaland");
    }

    //Delete Player WHo Doesnt exist
    @Test
    void shouldThrowExceptionWhenDeletingNonExistingPlayer() {

        // 1. Tell Mockito that the player does not exist
        when(playerRepository.existsById("Unknown Player"))
                .thenReturn(false);

        // 2. Check whether the expected exception is thrown
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> playerService.deletePlayer("Unknown Player")
        );

        // 3. Check exception message
        assertEquals(
                "Player with name \"Unknown Player\" does not exist",
                exception.getMessage()
        );

        // 4. Verify that deleteById was never called
        verify(playerRepository, never())
                .deleteById("Unknown Player");
    }

    //Get All Players
    @Test
    void shouldReturnAllPlayers() {

        // 1. Create sample players
        Player player1 = new Player("Erling Haaland");
        Player player2 = new Player("Kevin De Bruyne");

        List<Player> players = Arrays.asList(player1, player2);

        // 2. Tell Mockito what the repository should return
        when(playerRepository.findAll()).thenReturn(players);

        // 3. Call service method
        List<Player> result = playerService.getPlayers();

        // 4. Verify results
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Erling Haaland", result.get(0).getName());
        assertEquals("Kevin De Bruyne", result.get(1).getName());

        // 5. Verify repository method was called once
        verify(playerRepository, times(1)).findAll();
    }

    //Get All Players By Team
    @Test
    void shouldReturnPlayersFromSelectedTeam() {

        // 1. Create sample players
        Player player1 = new Player("Erling Haaland");
        player1.setTeam("Manchester City");
        player1.setPosition("FW");

        Player player2 = new Player("Kevin De Bruyne");
        player2.setTeam("Manchester City");
        player2.setPosition("MF");

        Player player3 = new Player("Mohamed Salah");
        player3.setTeam("Liverpool");
        player3.setPosition("FW");

        // 2. Prepare repository response
        List<Player> players = Arrays.asList(player1, player2, player3);

        when(playerRepository.findAll()).thenReturn(players);

        // 3. Get Manchester City players
        List<Player> result =
                playerService.getPlayersFromTeam("Manchester City");

        // 4. Verify results
        assertEquals(2, result.size());
        assertEquals("Erling Haaland", result.get(0).getName());
        assertEquals("Kevin De Bruyne", result.get(1).getName());

        // 5. Verify repository call
        verify(playerRepository, times(1)).findAll();
    }

    //Search Players By Name
    @Test
    void shouldSearchPlayersByName() {

        // 1. Create sample players
        Player player1 = new Player("Erling Haaland");
        Player player2 = new Player("Kevin De Bruyne");
        Player player3 = new Player("Haaland Junior");

        // 2. Prepare repository response
        List<Player> players = Arrays.asList(player1, player2, player3);

        when(playerRepository.findAll()).thenReturn(players);

        // 3. Search by name
        List<Player> result = playerService.getPlayersByName("Haaland");

        // 4. Verify results
        assertEquals(2, result.size());
        assertEquals("Erling Haaland", result.get(0).getName());
        assertEquals("Haaland Junior", result.get(1).getName());

        // 5. Verify repository call
        verify(playerRepository, times(1)).findAll();
    }

    //Search Players By Position
    @Test
    void shouldSearchPlayersByPosition() {

        // 1. Create sample players
        Player player1 = new Player("Erling Haaland");
        player1.setPosition("FW");

        Player player2 = new Player("Kevin De Bruyne");
        player2.setPosition("MF");

        Player player3 = new Player("Mohamed Salah");
        player3.setPosition("FW");

        // 2. Prepare repository response
        List<Player> players = Arrays.asList(player1, player2, player3);

        when(playerRepository.findAll()).thenReturn(players);

        // 3. Search by position
        List<Player> result = playerService.getPlayersByPosition("FW");

        // 4. Verify results
        assertEquals(2, result.size());
        assertEquals("Erling Haaland", result.get(0).getName());
        assertEquals("Mohamed Salah", result.get(1).getName());

        // 5. Verify repository call
        verify(playerRepository, times(1)).findAll();
    }

    //Search Players By Name
    @Test
    void shouldSearchPlayersByNation() {

        // 1. Create sample players
        Player player1 = new Player("Erling Haaland");
        player1.setNation("Norway");

        Player player2 = new Player("Kevin De Bruyne");
        player2.setNation("Belgium");

        Player player3 = new Player("Martin Odegaard");
        player3.setNation("Norway");

        // 2. Prepare repository response
        List<Player> players = Arrays.asList(player1, player2, player3);

        when(playerRepository.findAll()).thenReturn(players);

        // 3. Search by nation
        List<Player> result = playerService.getPlayersByNation("Norway");

        // 4. Verify results
        assertEquals(2, result.size());
        assertEquals("Erling Haaland", result.get(0).getName());
        assertEquals("Martin Odegaard", result.get(1).getName());

        // 5. Verify repository call
        verify(playerRepository, times(1)).findAll();
    }
}
