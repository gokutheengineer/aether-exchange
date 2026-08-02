package exchange.transport;

import io.aeron.Aeron;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.logbuffer.FragmentHandler;
import org.agrona.concurrent.BusySpinIdleStrategy;
import org.agrona.concurrent.IdleStrategy;

/**
 * Phase 1 - the READ end of an Aeron stream.
 * Run this FIRST (it binds the UDP port and waits):  ./gradlew runSubscriber
 * Stop it with Ctrl-C.
 */
public class EchoSubscriber {

    public static void main(String[] args) {
        try (MediaDriver driver = MediaDriver.launchEmbedded();
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Subscription subscription = aeron.addSubscription(EchoPublisher.CHANNEL, EchoPublisher.STREAM_ID)) {

            // What the polling thread does when there's nothing to read (CPU vs latency dial).
            IdleStrategy idle = new BusySpinIdleStrategy();

            // Called once per received message fragment.
            FragmentHandler handler = (buffer, offset, length, header) -> {
                // TODO(you): read the message back with buffer.getStringAscii(offset) and print it.
            };

            System.out.println("Subscriber listening on " + EchoPublisher.CHANNEL + " ... (Ctrl-C to stop)");

            // TODO(you): loop forever. Each pass:
            //   int fragments = subscription.poll(handler, 10);   // 10 = max fragments per poll
            //   idle.idle(fragments);                             // back off only when nothing arrived
        }
    }
}
