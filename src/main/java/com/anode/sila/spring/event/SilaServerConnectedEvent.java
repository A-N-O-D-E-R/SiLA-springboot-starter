package com.anode.sila.spring.event;

import com.anode.sila.context.ServerContext;
import org.springframework.context.ApplicationEvent;

/**
 * Spring ApplicationEvent published when a SiLA server connection is established.
 * <p>
 * Listen to this event using {@link org.springframework.context.event.EventListener}:
 * <pre>
 * {@literal @}EventListener
 * public void onServerConnected(SilaServerConnectedEvent event) {
 *     ServerContext serverCtx = event.getServerContext();
 *     System.out.println("Connected to: " + serverCtx.getServerUuid());
 * }
 * </pre>
 */
public class SilaServerConnectedEvent extends ApplicationEvent {

    private final ServerContext serverContext;

    public SilaServerConnectedEvent(Object source, ServerContext serverContext) {
        super(source);
        this.serverContext = serverContext;
    }

    /**
     * Gets the ServerContext for the newly connected server.
     *
     * @return The ServerContext.
     */
    public ServerContext getServerContext() {
        return serverContext;
    }
}
