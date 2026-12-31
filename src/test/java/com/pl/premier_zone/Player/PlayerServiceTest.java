package com.pl.premier_zone.Player;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
//    @Test
//    void shouldAddPlayerSuccessfully()
//    {
//
//        // Arrange
//        Player player = new Player(
//                "Erling Haaland",
//                "Norway",
//                "FW",
//                25,
//                30,
//                28,
//                2400.0,
//                22.0,
//                5.0,
//                3.0,
//                2.0,
//                0.0,
//                20.0,
//                4.0,
//                "Manchester City"
//        );
//
//        when(playerRepository.existsById("Erling Haaland"))
//                .thenReturn(false);
//
//        when(playerRepository.save(player))
//                .thenReturn(player);
//
//        // Act
//        Player result = playerService.addPlayer(player);
//
//        // Assert
//        assertNotNull(result);
//
//        assertEquals("Erling Haaland", result.getName());
//
//        assertEquals("Manchester City", result.getTeam());
//
//        verify(playerRepository, times(1))
//                .existsById("Erling Haaland");
//
//        verify(playerRepository, times(1))
//                .save(player);
//    }


    //Test if Duplicate player
    @Test
    void shouldThrowExceptionWhenPlayerAlreadyExists() {

        // Arrange
        Player player = new Player("Erling Haaland");

        when(playerRepository.existsById("Erling Haaland"))
                .thenReturn(true);

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> playerService.addPlayer(player)
        );

        assertEquals(
                "Player with name \"Erling Haaland\" already exists",
                exception.getMessage()
        );

        verify(playerRepository, never()).save(any(Player.class));
    }

}
