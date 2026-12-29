package com.ai.knowledge.service.impl;

import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.ai.knowledge.mapper.FilesVectorMapper;
import com.ai.knowledge.domain.FilesVector;
import com.ai.knowledge.service.IFilesVectorService;

/**
 * 知识库文件Service业务层处理
 * 
 * @author ai
 * @date 2025-08-19
 */
@Service
public class FilesVectorServiceImpl implements IFilesVectorService
{
    private static final Logger logger = LoggerFactory.getLogger(FilesVectorServiceImpl.class);

    @Autowired
    private FilesVectorMapper filesVectorMapper;

    /**
     * 查询知识库文件
     * 
     * @param id 知识库文件主键
     * @return 知识库文件
     */
    @Override
    public FilesVector selectFilesVectorById(Long id)
    {
        return filesVectorMapper.selectFilesVectorById(id);
    }

        /**
     * 查询知识库文件列表
     *
     * @param filesVector 知识库文件
     * @return 知识库文件
     */
    @Override
    // 暂时禁用查询缓存，确保数据实时性
    // @Cacheable(value = "filesVector", key = "'list_' + #filesVector.name + '_' + #filesVector.fileFormat + '_' + #filesVector.userId")
    public List<FilesVector> selectFilesVectorList(FilesVector filesVector)
    {
        logger.info("Service层查询知识库文件列表，参数: {}", filesVector);

        List<FilesVector> result = filesVectorMapper.selectFilesVectorList(filesVector);

        logger.info("Service层查询结果: {}条记录", result != null ? result.size() : 0);

        return result;
    }

    /**
     * 新增知识库文件
     *
     * @param filesVector 知识库文件
     * @return 结果
     */
    @Override
    @Transactional
    @CacheEvict(value = "filesVector", allEntries = true)
    public int insertFilesVector(FilesVector filesVector)
    {
        return filesVectorMapper.insertFilesVector(filesVector);
    }

        /**
     * 批量新增知识库文件
     *
     * @param filesList 知识库文件列表
     * @return 结果
     */
    @Override
    @Transactional
    @CacheEvict(value = "filesVector", allEntries = true)
    public int batchInsertFilesVector(List<FilesVector> filesList)
    {
        if (filesList == null || filesList.isEmpty()) {
            return 0;
        }
        
        int totalInserted = 0;
        for (FilesVector file : filesList) {
            totalInserted += filesVectorMapper.insertFilesVector(file);
        }
        return totalInserted;
    }

    /**
     * 修改知识库文件
     *
     * @param filesVector 知识库文件
     * @return 结果
     */
    @Override
    @Transactional
    @CacheEvict(value = "filesVector", allEntries = true)
    public int updateFilesVector(FilesVector filesVector)
    {
        return filesVectorMapper.updateFilesVector(filesVector);
    }

            /**
     * 批量删除知识库文件
     *
     * @param ids 需要删除的知识库文件主键
     * @return 结果
     */
    @Override
    @Transactional
    @CacheEvict(value = "filesVector", allEntries = true)
    public int deleteFilesVectorByIds(Long[] ids)
    {
        logger.info("开始批量删除知识库文件，ID列表: {}", Arrays.toString(ids));

        if (ids == null || ids.length == 0) {
            logger.warn("删除ID列表为空，不执行删除操作");
            return 0;
        }

        int result = filesVectorMapper.deleteFilesVectorByIds(ids);
        logger.info("批量删除知识库文件完成，预计删除{}个文件，实际删除{}个文件", ids.length, result);

        return result;
    }

            /**
     * 删除知识库文件信息
     *
     * @param id 知识库文件主键
     * @return 结果
     */
    @Override
    @Transactional
    @CacheEvict(value = "filesVector", allEntries = true)
    public int deleteFilesVectorById(Long id)
    {
        logger.info("开始删除知识库文件，ID: {}", id);

        if (id == null) {
            logger.warn("删除ID为空，不执行删除操作");
            return 0;
        }

        int result = filesVectorMapper.deleteFilesVectorById(id);
        logger.info("删除知识库文件完成，ID: {}, 删除结果: {}", id, result);

        return result;
    }

    /**
     * 搜索知识库文件
     * 
     * @param filesVector 搜索条件
     * @return 知识库文件集合
     */
    @Override
    public List<FilesVector> searchFilesVector(FilesVector filesVector)
    {
        return filesVectorMapper.searchFilesVector(filesVector);
    }

    /**
     * 获取文件统计信息
     * 
     * @return 统计信息
     */
    @Override
    public List<java.util.Map<String, Object>> getFilesStats()
    {
        return filesVectorMapper.getFilesStats();
    }
}
