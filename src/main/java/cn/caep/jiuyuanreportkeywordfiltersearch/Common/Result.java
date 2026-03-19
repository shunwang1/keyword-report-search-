package cn.caep.jiuyuanreportkeywordfiltersearch.Common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
public class Result {

    private Integer code;//响应码，1 成功；0 失败；400 参数错误；401 未登录/会话失效；403 无权限；404 资源不存在；409 资源冲突；500服务器异常
    private String msg;//响应码 描述字符串
    private Object data; // 返回的数据
    private String traceId;// 返回时间

    public Result() {}
    public Result(Integer code, String msg, Object data, String traceId) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.traceId = traceId;
    }

    //查询 成功响应
    public static Result success(Integer code, String msg, Object data, String traceId) {
        return new Result(code,msg,data,traceId);
    }

    //增删改 成功响应
    public static Result success(Integer code, String msg,String traceId) {
        return new Result(code,msg,null,traceId);
    }

    //失败响应
    public static Result error(Integer code, String msg,String traceId) {
        return new Result(code,msg,null,traceId);
    }



}
