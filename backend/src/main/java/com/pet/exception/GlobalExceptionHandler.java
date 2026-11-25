package com.pet.exception;

import com.pet.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * <p>使用 {@code @RestControllerAdvice} 注解，拦截所有 Controller 层抛出的异常，
 * 统一封装为 {@link Result} 格式返回给前端，避免将系统内部错误信息直接暴露给用户。</p>
 *
 * <p>处理的异常类型包括：</p>
 * <ul>
 *   <li>参数校验异常（{@link MethodArgumentNotValidException}）</li>
 *   <li>自定义业务异常（{@link RuntimeException}）</li>
 *   <li>未知系统异常（{@link Exception}）</li>
 * </ul>
 *
 * @author pet
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 日志记录器 */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理参数校验异常
     *
     * <p>当使用 @Valid 或 @Validated 注解进行参数校验失败时，
     * 会抛出此异常。该方法将所有校验错误信息拼接后返回给前端。</p>
     *
     * @param e       参数校验异常
     * @param request HTTP 请求对象
     * @return 包含校验错误信息的统一响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("参数校验失败，请求路径：{}，错误信息：{}", request.getRequestURI(), e.getMessage());

        // 提取所有字段校验错误信息，拼接为一个字符串
        BindingResult bindingResult = e.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        String errorMessage = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));

        return Result.error(400, errorMessage);
    }

    /**
     * 处理运行时异常（包括自定义业务异常）
     *
     * <p>业务层通过抛出 {@link RuntimeException} 来表示业务逻辑错误，
     * 例如"用户名已存在"、"密码错误"等。该方法捕获这些异常并返回友好的错误提示。</p>
     *
     * @param e       运行时异常
     * @param request HTTP 请求对象
     * @return 包含错误信息的统一响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常，请求路径：{}，错误信息：{}", request.getRequestURI(), e.getMessage(), e);
        return Result.error(e.getMessage());
    }

    /**
     * 处理所有未被捕获的异常（兜底处理）
     *
     * <p>当出现未预料到的异常时，该方法会捕获并返回通用的错误提示，
     * 同时将详细的异常信息记录到日志中，方便排查问题。</p>
     *
     * @param e       未知异常
     * @param request HTTP 请求对象
     * @return 包含通用错误提示的统一响应结果
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常，请求路径：{}，错误信息：{}", request.getRequestURI(), e.getMessage(), e);
        return Result.error("系统繁忙，请稍后再试");
    }
}
