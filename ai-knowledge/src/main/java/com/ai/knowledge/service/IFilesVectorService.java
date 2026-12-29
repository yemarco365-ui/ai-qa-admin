package com.ai.knowledge.service;

import java.util.List;
import com.ai.knowledge.domain.FilesVector;

/**
 * 知识库文件Service接口
 * 
 * @author ai
 * @date 2025-08-19
 */
public interface IFilesVectorService 
{
    /**
     * 查询知识库文件
     * 
     * @param id 知识库文件主键
     * @return 知识库文件
     */
    public FilesVector selectFilesVectorById(Long id);

    /**
     * 查询知识库文件列表
     * 
     * @param filesVector 知识库文件
     * @return 知识库文件集合
     */
    public List<FilesVector> selectFilesVectorList(FilesVector filesVector);

    /**
     * 新增知识库文件
     * 
     * @param filesVector 知识库文件
     * @return 结果
     */
    public int insertFilesVector(FilesVector filesVector);

    /**
     * 批量新增知识库文件
     * 
     * @param filesList 知识库文件列表
     * @return 结果
     */
    public int batchInsertFilesVector(List<FilesVector> filesList);

    /**
     * 修改知识库文件
     * 
     * @param filesVector 知识库文件
     * @return 结果
     */
    public int updateFilesVector(FilesVector filesVector);

    /**
     * 批量删除知识库文件
     * 
     * @param ids 需要删除的知识库文件主键集合
     * @return 结果
     */
    public int deleteFilesVectorByIds(Long[] ids);

    /**
     * 删除知识库文件信息
     * 
     * @param id 知识库文件主键
     * @return 结果
     */
    public int deleteFilesVectorById(Long id);

    /**
     * 搜索知识库文件
     * 
     * @param filesVector 搜索条件
     * @return 知识库文件集合
     */
    public List<FilesVector> searchFilesVector(FilesVector filesVector);

    /**
     * 获取文件统计信息
     * 
     * @return 统计信息
     */
    public List<java.util.Map<String, Object>> getFilesStats();
}
