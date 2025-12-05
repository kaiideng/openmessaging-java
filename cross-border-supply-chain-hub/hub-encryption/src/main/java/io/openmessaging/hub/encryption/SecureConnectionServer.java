package io.openmessaging.hub.encryption;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLException;
import java.security.cert.CertificateException;

/**
 * Secure Connection Server for handling encrypted long connections from cross-border logistics terminals.
 * Supports up to 250,000+ concurrent connections using Netty with SSL/TLS encryption.
 */
@Component
public class SecureConnectionServer {
    private static final Logger logger = LoggerFactory.getLogger(SecureConnectionServer.class);

    @Value("${secure.connection.server.port:8443}")
    private int port;

    @Value("${secure.connection.ssl.cert.path}")
    private String sslCertPath;

    @Value("${secure.connection.ssl.key.path}")
    private String sslKeyPath;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    /**
     * Starts the secure connection server.
     * @throws SSLException if SSL context creation fails
     * @throws CertificateException if certificate loading fails
     */
    public void start() throws SSLException, CertificateException {
        // Configure SSL context
        SslContext sslCtx;
        if (sslCertPath != null && sslKeyPath != null) {
            sslCtx = SslContextBuilder.forServer(sslCertPath, sslKeyPath).build();
        } else {
            // Use self-signed certificate for development/testing
            SelfSignedCertificate ssc = new SelfSignedCertificate();
            sslCtx = SslContextBuilder.forServer(ssc.certificate(), ssc.privateKey()).build();
        }

        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
             .channel(NioServerSocketChannel.class)
             .option(ChannelOption.SO_BACKLOG, 1024)
             .childOption(ChannelOption.SO_KEEPALIVE, true)
             .childOption(ChannelOption.TCP_NODELAY, true)
             .childHandler(new ChannelInitializer<SocketChannel>() {
                 @Override
                 public void initChannel(SocketChannel ch) throws Exception {
                     ch.pipeline()
                         .addLast(sslCtx.newHandler(ch.alloc()))
                         .addLast(new LengthFieldBasedFrameDecoder(1024 * 1024, 0, 4, 0, 4))
                         .addLast(new LengthFieldPrepender(4))
                         .addLast(new StringDecoder())
                         .addLast(new StringEncoder())
                         .addLast(new SecureConnectionHandler());
                 }
             });

            ChannelFuture f = b.bind(port).sync();
            logger.info("Secure Connection Server started on port {}", port);
            f.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            logger.error("Server interrupted", e);
            Thread.currentThread().interrupt();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    /**
     * Stops the secure connection server.
     */
    public void stop() {
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        logger.info("Secure Connection Server stopped");
    }
}