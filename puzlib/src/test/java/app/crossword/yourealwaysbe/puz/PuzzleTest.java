package app.crossword.yourealwaysbe.puz;

import org.junit.jupiter.api.Test;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

public class PuzzleTest {

    @Test
    public void testEmptyBoxesCrash() {
        Puzzle puzzle = new Puzzle();
        // This is valid according to setBoxes if height is 0
        puzzle.setBoxes(new Box[0][0]);

        try {
            puzzle.getBoxesList();
        } catch (IndexOutOfBoundsException e) {
            fail("Should not throw IndexOutOfBoundsException for empty boxes");
        }
    }

    @Test
    public void testSerializationWithImageTag() throws IOException, ClassNotFoundException {
        Puzzle puzzle = new Puzzle();
        Box[][] boxes = new Box[1][1];
        boxes[0][0] = new Box();
        boxes[0][0].setSolution('A');
        puzzle.setBoxes(boxes);

        PuzImage image = new PuzImage("http://example.com/image.png", 0, 0, 1, 1);
        // Set a non-serializable object as tag
        image.setTag(new Object());
        puzzle.addImage(image);

        // Serialize
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(bos);
        out.writeObject(puzzle);
        out.close();

        // Deserialize
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream in = new ObjectInputStream(bis);
        Puzzle deserialized = (Puzzle) in.readObject();

        assertNotNull(deserialized);
        assertEquals(1, deserialized.getImages().size());
        PuzImage deserializedImage = deserialized.getImages().get(0);
        assertEquals("http://example.com/image.png", deserializedImage.getURL());
        // Tag should be null after deserialization because Object is not serializable
        // But if we don't mark it transient, writeObject will fail
        assertNull(deserializedImage.getTag());
    }
}
