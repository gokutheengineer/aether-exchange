package exchange.transport;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.driver.MediaDriver;
import org.agrona.concurrent.BackoffIdleStrategy;
import org.agrona.concurrent.IdleStrategy;
import org.agrona.concurrent.UnsafeBuffer;

import java.nio.ByteBuffer;

public class EchoPublisher {

    // A "channel" = transport + endpoint. UDP loopback so two separate JVMs can
    // talk.
    static final String CHANNEL = "aeron:udp?endpoint=localhost:40123";
    // Many logical streams can share a channel; the stream id disambiguates them.
    static final int STREAM_ID = 1001;

    static String codeName(long code) {
        if (code == Publication.BACK_PRESSURED) {
            return "BACK_PRESSURED";
        } else if (code == Publication.NOT_CONNECTED) {
            return "NOT_CONNECTED";
        } else if (code == Publication.ADMIN_ACTION) {
            return "ADMIN_ACTION";
        } else if (code == Publication.CLOSED) {
            return "CLOSED";
        } else if (code == Publication.MAX_POSITION_EXCEEDED) {
            return "MAX_POSITION_EXCEEDED";
        } else {
            return "Unknown error: " + code;
        }
    }

    public static void main(String[] args) {
        // try-with-resources: each of these is Closeable and shuts down cleanly at the
        // end. Closable / Autoclosable is a Java interface with one close() method.
        // with try, java autocalls .close() on each of them at the end.
        try (MediaDriver driver = MediaDriver.launchEmbedded();
                Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                Publication publication = aeron.addPublication(CHANNEL, STREAM_ID)) {

            // Reusable off-heap buffer.
            // unsafe = Fast.
            // no exceptions, it does no bounds checking, or when you write to bad offset.
            // It gives memory crash.
            UnsafeBuffer buffer = new UnsafeBuffer(ByteBuffer.allocateDirect(256));
            IdleStrategy idle = new BackoffIdleStrategy();

            for (int i = 0; i < 20; i++) {
                int length = buffer.putStringAscii(0, "hello " + i); // writes a length-prefixed string
                long offerReturn = 0;

                while ((offerReturn = publication.offer(buffer, 0, length)) < 0) {
                    if ((offerReturn == Publication.BACK_PRESSURED) || (offerReturn == Publication.NOT_CONNECTED)
                            || (offerReturn == Publication.ADMIN_ACTION)) {
                        System.out.println(codeName(offerReturn));
                        idle.idle();
                    } else {
                        // terminal error, exit the program
                        System.out.println("Terminal error, code: " + codeName(offerReturn));
                        return;
                    }
                }

                System.out.println("Message accepted: " + offerReturn);
                idle.reset();
            }
        }
    }
}
