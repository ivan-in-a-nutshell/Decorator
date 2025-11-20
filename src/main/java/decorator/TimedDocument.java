package decorator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TimedDocument extends AbstractDecorator {
    public TimedDocument(Document smartDocument) {
        super(smartDocument);
    }

    @Override
    public String parse() {
        long start = System.nanoTime();

        String result = super.parse();

        long end = System.nanoTime();
        long durationInMs = (end - start) / 1_000_000;

        System.out.printf("Parsing took %d ms%n", durationInMs);

        return result;
    }
}
