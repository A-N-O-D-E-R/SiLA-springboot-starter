package com.anode.sila.spring.event;

import com.anode.sila.context.ServerContext;
import org.springframework.context.ApplicationEvent;

/**
 * Spring ApplicationEvent published when a SiLA server connection state changes.
 * <p>
 * This event is fired when a server goes online, offline, or has other state changes.
 * <p>
 * Listen to this event using {@link org.springframework.context.event.EventListener}:
 * <pre>
 * {@literal @}EventListener
 * public void onServerStateChanged(SilaServerStateChangedEvent event) {
 *     ServerContext serverCtx = event.getServerContext();
 *     boolean online = serverCtx.isOnline();
 *     System.out.println("Server " + serverCtx.getServerUuid() +
 *                        " is " + (online ? "online" : "offline"));
 * }
 * </pre>
 */
public class SilaServerStateChangedEvent extends ApplicationEvent {

    private final ServerContext serverContext;

    public SilaServerStateChangedEvent(Object source, ServerContext serverContext) {
        super(source);
        this.serverContext = serverContext;
    }

    /**
     * Gets the ServerContext for the server whose state changed.
     *
     * @return The ServerContext.
     */
    public ServerContext getServerContext() {
        return serverContext;
    }
}
