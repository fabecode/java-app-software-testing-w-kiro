package scorekeep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class TicTacToeTest {

  // --- getRules() tests ---

  @Test
  void getRules_returnsValidRulesObject() {
    Rules rules = TicTacToe.getRules();
    assertNotNull(rules);
    assertEquals("TicTacToe", rules.getId());
    assertEquals("Tic Tac Toe", rules.getName());
  }

  @Test
  void getRules_hasCorrectInitialState() {
    Rules rules = TicTacToe.getRules();
    String initialState = rules.getInitialState();
    // Initial state: "X" (X goes first) + 9 spaces
    assertEquals("X         ", initialState);
    assertEquals(10, initialState.length());
    assertEquals('X', initialState.charAt(0));
  }

  @Test
  void getRules_hasCorrectMetadata() {
    Rules rules = TicTacToe.getRules();
    assertEquals(1, rules.getUsers().length);
    assertEquals(Integer.valueOf(2), rules.getUsers()[0]);
    assertEquals(Integer.valueOf(0), rules.getTeams());
  }

  // --- move() tests ---

  @Test
  void move_xPlacesOnEmptyBoard() {
    String state = "X         ";
    String result = TicTacToe.move(state, "X1");
    assertEquals('X', result.charAt(1));
    assertEquals('O', result.charAt(0)); // turn switches to O
  }

  @Test
  void move_oPlacesAfterX() {
    String state = "OX        ";
    String result = TicTacToe.move(state, "O2");
    assertEquals('O', result.charAt(2));
    assertEquals('X', result.charAt(0)); // turn switches to X
  }

  @Test
  void move_wrongTurnDoesNotChangeState() {
    String state = "X         ";
    // O tries to move but it's X's turn
    String result = TicTacToe.move(state, "O1");
    assertEquals(' ', result.charAt(1)); // space unchanged
    assertEquals('X', result.charAt(0)); // turn unchanged
  }

  @Test
  void move_fullGameXWinsTopRow() {
    // X plays 1,2,3 (top row), O plays 4,5
    String state = "X         ";
    state = TicTacToe.move(state, "X1");
    state = TicTacToe.move(state, "O4");
    state = TicTacToe.move(state, "X2");
    state = TicTacToe.move(state, "O5");
    state = TicTacToe.move(state, "X3");
    assertEquals('A', state.charAt(0)); // A = X wins
  }

  @Test
  void move_fullGameOWins() {
    // O wins with diagonal 1,5,9
    String state = "X         ";
    state = TicTacToe.move(state, "X4");
    state = TicTacToe.move(state, "O1");
    state = TicTacToe.move(state, "X2");
    state = TicTacToe.move(state, "O5");
    state = TicTacToe.move(state, "X6");
    state = TicTacToe.move(state, "O9");
    assertEquals('B', state.charAt(0)); // B = O wins
  }

  @Test
  void gameplayTest() {
    Rules rules = TicTacToe.getRules();
    String state = rules.getInitialState();
    List<String> moves = new ArrayList<String>(Arrays.asList("X1", "O3", "X4", "O6", "X7"));
    for (String move : moves) {
      state = TicTacToe.move(state, move);
    }
    assertTrue(TicTacToe.checkWin(TicTacToe.toInt(state.toCharArray(), 'X')));
  }

  // --- checkWin() tests ---

  @Test
  void checkWin_topRow() {
    // 111000000 = 448
    assertTrue(TicTacToe.checkWin(448));
  }

  @Test
  void checkWin_middleRow() {
    // 000111000 = 56
    assertTrue(TicTacToe.checkWin(56));
  }

  @Test
  void checkWin_bottomRow() {
    // 000000111 = 7
    assertTrue(TicTacToe.checkWin(7));
  }

  @Test
  void checkWin_leftColumn() {
    // 100100100 = 292
    assertTrue(TicTacToe.checkWin(292));
  }

  @Test
  void checkWin_middleColumn() {
    // 010010010 = 146
    assertTrue(TicTacToe.checkWin(146));
  }

  @Test
  void checkWin_rightColumn() {
    // 001001001 = 73
    assertTrue(TicTacToe.checkWin(73));
  }

  @Test
  void checkWin_diagonal() {
    // 100010001 = 273
    assertTrue(TicTacToe.checkWin(273));
  }

  @Test
  void checkWin_antiDiagonal() {
    // 001010100 = 84
    assertTrue(TicTacToe.checkWin(84));
  }

  @Test
  void checkWin_noWin() {
    assertFalse(TicTacToe.checkWin(0));
    assertFalse(TicTacToe.checkWin(3)); // only 2 in a row
  }

  @Test
  void checkWin_withExtraPieces() {
    // State "OX O XO  X" — X has diagonal win with extra pieces
    String state = "OX O XO  X";
    assertTrue(TicTacToe.checkWin(TicTacToe.toInt(state.toCharArray(), 'X')));
  }

  // --- toInt() tests ---

  @Test
  void toInt_emptyBoard() {
    char[] state = "X         ".toCharArray();
    assertEquals(0, TicTacToe.toInt(state, 'O'));
  }

  @Test
  void toInt_singlePiece() {
    char[] state = "OX        ".toCharArray();
    // X is at position 1, which is bit 9 (from right) = 512... 
    // Actually toInt iterates from end: position 1 from left = position 9 from right
    int result = TicTacToe.toInt(state, 'X');
    assertTrue(result > 0);
  }
}
