package io.openmessaging.admin.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 管理控制台控制器
 */
@Controller
@RequestMapping("/")
public class AdminController {

    /**
     * 首页 - 显示系统概览
     *
     * @param model 模型对象
     * @return 首页视图
     */
    @GetMapping("/")
    public String index(Model model) {
        // 这里可以添加系统概览数据
        model.addAttribute("pageTitle", "OpenMessaging 管理控制台");
        return "index"; // 对应templates/index.html
    }

    /**
     * 节点管理页面 - 显示所有节点信息
     *
     * @param model 模型对象
     * @return 节点管理视图
     */
    @GetMapping("/nodes")
    public String nodes(Model model) {
        model.addAttribute("pageTitle", "节点管理");
        return "nodes"; // 对应templates/nodes.html
    }

    /**
     * 路由拓扑页面 - 显示消息路由拓扑
     *
     * @param model 模型对象
     * @return 路由拓扑视图
     */
    @GetMapping("/routing")
    public String routing(Model model) {
        model.addAttribute("pageTitle", "路由拓扑");
        return "routing"; // 对应templates/routing.html
    }

    /**
     * 消息补发页面 - 显示消息补发进度和手动补发操作
     *
     * @param model 模型对象
     * @return 消息补发视图
     */
    @GetMapping("/message-replay")
    public String messageReplay(Model model) {
        model.addAttribute("pageTitle", "消息补发");
        return "message-replay"; // 对应templates/message-replay.html
    }

    /**
     * 缓存消息页面 - 显示断连缓存的消息和追溯功能
     *
     * @param model 模型对象
     * @return 缓存消息视图
     */
    @GetMapping("/cached-messages")
    public String cachedMessages(Model model) {
        model.addAttribute("pageTitle", "缓存消息");
        return "cached-messages"; // 对应templates/cached-messages.html
    }

    /**
     * 系统配置页面 - 显示和修改系统配置
     *
     * @param model 模型对象
     * @return 系统配置视图
     */
    @GetMapping("/config")
    public String config(Model model) {
        model.addAttribute("pageTitle", "系统配置");
        return "config"; // 对应templates/config.html
    }
}