package io.openmessaging.industrial;

import io.openmessaging.industrial.encryption.MessageEncryptionService;
import io.openmessaging.industrial.message.HighPerformanceMessageService;
import io.openmessaging.industrial.message.SecureMessage;
import io.openmessaging.industrial.message.SecurityLevel;
import io.openmessaging.industrial.permission.PermissionValidationService;
import io.openmessaging.industrial.permission.PermissionValidationService.PermissionValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 安全消息交换平台的核心功能测试类
 */
@SpringBootTest
public class SecureMessageExchangePlatformTest {

    @Autowired
    private MessageEncryptionService encryptionService;

    @Autowired
    private PermissionValidationService permissionValidationService;

    @Autowired
    private HighPerformanceMessageService highPerformanceMessageService;

    private String testMessage;
    private SecurityLevel testSecurityLevel;
    private String testOperationDepartmentId;
    private String testTargetDepartmentId;

    /**
     * 测试前的准备工作
     */
    @BeforeEach
    public void setup() {
        testMessage = "这是一条测试消息，包含敏感信息。";
        testSecurityLevel = SecurityLevel.SECRET;
        testOperationDepartmentId = "departmentA";
        testTargetDepartmentId = "departmentB";
    }

    /**
     * 测试消息加密和解密功能
     */
    @Test
    public void testMessageEncryptionAndDecryption() {
        try {
            // 加密消息
            SecureMessage encryptedMessage = encryptionService.encryptMessage(testMessage, testSecurityLevel);

            // 验证加密结果
            assertNotNull(encryptedMessage);
            assertNotNull(encryptedMessage.getMessageId());
            assertNotNull(encryptedMessage.getEncryptedContent());
            assertNotNull(encryptedMessage.getIv());
            assertEquals(testSecurityLevel, encryptedMessage.getSecurityLevel());
            assertNotEquals(testMessage, encryptedMessage.getEncryptedContent());

            // 解密消息
            String decryptedMessage = encryptionService.decryptMessage(encryptedMessage);

            // 验证解密结果
            assertNotNull(decryptedMessage);
            assertEquals(testMessage, decryptedMessage);

            System.out.println("消息加密和解密功能测试通过！");
        } catch (Exception e) {
            fail("消息加密和解密功能测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试权限校验功能
     */
    @Test
    public void testPermissionValidation() {
        try {
            // 测试有权限的情况
            PermissionValidationResult result1 = permissionValidationService.validatePermission(
                    testOperationDepartmentId, testTargetDepartmentId, testSecurityLevel);

            assertNotNull(result1);
            assertTrue(result1.isGranted());
            assertEquals("权限校验通过", result1.getMessage());

            // 测试没有权限的情况
            PermissionValidationResult result2 = permissionValidationService.validatePermission(
                    testTargetDepartmentId, testOperationDepartmentId, SecurityLevel.TOP_SECRET);

            assertNotNull(result2);
            assertFalse(result2.isGranted());
            assertTrue(result2.getMessage().contains("没有权限"));

            System.out.println("权限校验功能测试通过！");
        } catch (Exception e) {
            fail("权限校验功能测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试高性能消息发送功能
     */
    @Test
    public void testHighPerformanceMessageSending() {
        try {
            // 测试单条消息发送
            SecureMessage sentMessage = highPerformanceMessageService.sendMessageHighPerformance(
                    testMessage, testSecurityLevel, testOperationDepartmentId, testTargetDepartmentId);

            assertNotNull(sentMessage);
            assertNotNull(sentMessage.getMessageId());
            assertNotNull(sentMessage.getEncryptedContent());
            assertNotNull(sentMessage.getIv());
            assertEquals(testSecurityLevel, sentMessage.getSecurityLevel());
            assertEquals(testOperationDepartmentId, sentMessage.getOperationDepartmentId());
            assertEquals(testTargetDepartmentId, sentMessage.getTargetDepartmentId());

            // 验证消息计数器增加
            long messageCounter = highPerformanceMessageService.getMessageCounter();
            assertTrue(messageCounter >= 1);

            System.out.println("高性能消息发送功能测试通过！");
        } catch (Exception e) {
            fail("高性能消息发送功能测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试所有核心功能的集成
     */
    @Test
    public void testIntegrationOfAllCoreFunctions() {
        try {
            // 1. 权限校验
            PermissionValidationResult permissionResult = permissionValidationService.validatePermission(
                    testOperationDepartmentId, testTargetDepartmentId, testSecurityLevel);

            assertNotNull(permissionResult);
            assertTrue(permissionResult.isGranted());

            // 2. 高性能消息发送
            SecureMessage sentMessage = highPerformanceMessageService.sendMessageHighPerformance(
                    testMessage, testSecurityLevel, testOperationDepartmentId, testTargetDepartmentId);

            assertNotNull(sentMessage);

            // 3. 消息解密
            String decryptedMessage = encryptionService.decryptMessage(sentMessage);

            assertNotNull(decryptedMessage);
            assertEquals(testMessage, decryptedMessage);

            System.out.println("所有核心功能的集成测试通过！");
        } catch (Exception e) {
            fail("所有核心功能的集成测试失败：" + e.getMessage());
        }
    }
}
