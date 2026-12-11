package org.clean.common.workflow.spi;

import java.util.List;
import java.util.Map;

/**
 * 业务审批字段目录提供者（SPI）。
 *
 * <p>由各业务模块（如 hro 的合同模块）实现并注册为 Spring Bean，
 * 让"流程模板 - 配置字段"只展示该业务真实存在的字段，业务人员无需手填英文 key。
 *
 * <p>同时 {@link #loadBizSnapshot(String)} 提供按业务主键读取的真实业务快照，
 * 审批发起时工作流引擎用它按模板配置的字段权威地生成 formData，
 * 保证"配置了什么就存什么"，不依赖前端把整行业务数据传上来。
 *
 * <p>注意：接口定义在 common 层，system（工作流引擎）与各业务模块均可引用；
 * 运行期由 Spring 按 {@link #bizType()} 分发到具体实现。
 */
public interface WorkflowBizFieldProvider {

    /** 业务类型标识（即发起审批时传入的 bizType，也作为审批事件回调识别的业务标识），如 contract */
    String bizType();

    /** 业务模块中文名（用于配置字段时下拉选择，如：合同），默认取 bizType */
    default String moduleName() {
        return bizType();
    }

    /**
     * 返回该业务可配置展示的字段目录。不可配置时返回空列表。
     */
    default List<WorkflowBizFieldGroup> catalog() {
        return List.of();
    }

    /**
     * 按业务主键加载真实业务数据快照（与 catalog 中 key 对应的详情对象），
     * 返回字段 key -> 值的 Map；加载失败返回 null 表示放弃后端补全。
     */
    default Map<String, Object> loadBizSnapshot(String bizId) {
        return null;
    }
}
