package com.pet.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应结果封装类
 *
 * <p>所有后端接口统一返回该格式的响应数据，便于前端统一处理。</p>
 *
 * <p>响应格式示例：</p>
 * <pre>
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": { ... }
 * }
 * </pre>
 *
 * <p>状态码约定：</p>
 * <ul>
 *   <li>200 - 操作成功</li>
 *   <li>400 - 请求参数错误</li>
 *   <li>401 - 未登录或登录过期</li>
 *   <li>403 - 无权限访问</li>
 *   <li>500 - 服务器内部错误</li>
 * </ul>
 *
 * @author pet
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    /** 响应状态码 */
    private int code;

    /** 响应提示消息 */
    private String message;

    /** 响应数据（泛型，可以是任意类型的数据） */
    private Object data;

    /**
     * 操作成功（无返回数据）
     *
     * @return 成功的响应结果，code=200，message="操作成功"
     */
    public static Result success() {
        return new Result(200, "操作成功", null);
    }

    /**
     * 操作成功（带返回数据）
     *
     * @param data 返回给前端的数据
     * @return 成功的响应结果，code=200，message="操作成功"，包含数据
     */
    public static Result success(Object data) {
        return new Result(200, "操作成功", data);
    }

    /**
     * 操作失败（使用默认错误码 500）
     *
     * @param message 错误提示信息
     * @return 失败的响应结果，code=500
     */
    public static Result error(String message) {
        return new Result(500, message, null);
    }

    /**
     * 操作失败（自定义错误码）
     *
     * @param code    自定义错误状态码
     * @param message 错误提示信息
     * @return 失败的响应结果，包含自定义状态码和错误信息
     */
    public static Result error(int code, String message) {
        return new Result(code, message, null);
    }
}
