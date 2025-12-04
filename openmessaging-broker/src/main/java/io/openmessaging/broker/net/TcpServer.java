package io.openmessaging.broker.net;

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
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.CharsetUtil;

/**
 * 高性能TCP服务器
 * 支持百万级长连接，使用Netty框架实现
 */
public class TcpServer {

    private final int port;
    private final TcpServerHandler handler;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private ChannelFuture channelFuture;

    /**
     * 构造函数
     *
     * @param port 服务器端口
     * @param handler TCP服务器处理器
     */
    public TcpServer(int port, TcpServerHandler handler) {
        this.port = port;
        this.handler = handler;
    }

    /**
     * 启动TCP服务器
     *
     * @throws InterruptedException 中断异常
     */
    public void start() throws InterruptedException {
        // 创建Boss Group和Worker Group
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        try {
            // 创建ServerBootstrap
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .option(ChannelOption.SO_REUSEADDR, true)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.SO_SNDBUF, 65536)
                    .option(ChannelOption.SO_RCVBUF, 65536)
                    .handler(new LoggingHandler(LogLevel.INFO))
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            // 添加编解码器
                            ch.pipeline().addLast(
                                    new LengthFieldBasedFrameDecoder(1024 * 1024, 0, 4, 0, 4),
                                    new LengthFieldPrepender(4),
                                    new StringDecoder(CharsetUtil.UTF_8),
                                    new StringEncoder(CharsetUtil.UTF_8),
                                    handler
                            );
                        }
                    });

            // 绑定端口并启动服务器
            channelFuture = bootstrap.bind(port).sync();
            System.out.println("TCP server started on port " + port);

            // 等待服务器关闭
            channelFuture.channel().closeFuture().sync();
        } finally {
            // 优雅关闭线程池
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    /**
     * 停止TCP服务器
     *
     * @throws InterruptedException 中断异常
     */
    public void stop() throws InterruptedException {
        if (channelFuture != null) {
            // 关闭服务器通道
            channelFuture.channel().close().sync();
        }

        if (workerGroup != null) {
            // 优雅关闭Worker Group
            workerGroup.shutdownGracefully().sync();
        }

        if (bossGroup != null) {
            // 优雅关闭Boss Group
            bossGroup.shutdownGracefully().sync();
        }

        System.out.println("TCP server stopped on port " + port);
    }

    /**
     * 获取服务器端口
     *
     * @return 服务器端口
     */
    public int getPort() {
        return port;
    }
}
