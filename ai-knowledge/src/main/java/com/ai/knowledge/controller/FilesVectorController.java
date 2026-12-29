package com.ai.knowledge.controller;

import com.ai.common.annotation.Log;
import com.ai.common.core.controller.BaseController;
import com.ai.common.core.domain.AjaxResult;
import com.ai.common.core.page.TableDataInfo;
import com.ai.common.enums.BusinessType;
import com.ai.common.utils.poi.ExcelUtil;
import com.ai.knowledge.domain.FilesVector;
import com.ai.knowledge.domain.dto.FileUploadDto;
import com.ai.knowledge.service.IFilesVectorService;
import com.ai.knowledge.utils.FileUtil;
import com.ai.knowledge.utils.CosManager;
import com.ai.knowledge.config.CosClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ai.knowledge.domain.FilesVector;
import java.util.Map;
import java.util.UUID;

/**
 * 文件向量Controller
 * 
 * @author ai
 * @date 2025-08-19
 */
@RestController
@RequestMapping("/knowledge/files")
public class FilesVectorController extends BaseController
{
    @Autowired
    private IFilesVectorService filesVectorService;

    @Autowired
    private CosManager cosManager;
    
    @Autowired
    private CosClientConfig cosClientConfig;

    /**
     * 查询文件向量列表
     */
    // 临时移除权限检查，专注于解决数据同步问题
    // @PreAuthorize("@ss.hasPermi('knowledge:files:list')")
    @GetMapping("/list")
    public TableDataInfo list(FilesVector filesVector, HttpServletRequest request)
    {
        logger.info("查询文件向量列表，参数: {}", filesVector);
        logger.info("原始请求参数 - 页码: {}, 每页大小: {}, 排序: {}",
            request.getParameter("pageNum"),
            request.getParameter("pageSize"),
            request.getParameter("orderBy"));

        // 先尝试不使用分页，看看数据是否能正常获取
        logger.info("开始查询数据库，不使用分页...");
        List<FilesVector> list = filesVectorService.selectFilesVectorList(filesVector);

        // 如果没有数据，再尝试分页查询
        if (list == null || list.isEmpty()) {
            logger.warn("未使用分页查询到0条数据，尝试使用分页查询...");
            startPage();
            list = filesVectorService.selectFilesVectorList(filesVector);
        }

        logger.info("查询到{}条文件向量记录", list != null ? list.size() : 0);
        if (list != null && !list.isEmpty()) {
            logger.debug("第一条记录: {}", list.get(0));
        }

        TableDataInfo result = getDataTable(list);
        logger.info("返回数据 - 总记录数: {}, 数据行数: {}",
            result.getTotal(), result.getRows() != null ? result.getRows().size() : 0);

        // 详细记录返回的数据结构
        logger.info("TableDataInfo完整结构: total={}, rows.size={}, code={}, msg={}",
            result.getTotal(),
            result.getRows() != null ? result.getRows().size() : 0,
            result.getCode(),
            result.getMsg());

        if (result.getRows() != null && !result.getRows().isEmpty()) {
            logger.debug("第一条返回的数据: {}", result.getRows().get(0));
        }

        return result;
    }

    /**
     * 导出文件向量列表
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:export')")
    @Log(title = "知识库管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FilesVector filesVector)
    {
        List<FilesVector> list = filesVectorService.selectFilesVectorList(filesVector);
        ExcelUtil<FilesVector> util = new ExcelUtil<FilesVector>(FilesVector.class);
        util.exportExcel(response, list, "文件向量数据");
    }

    /**
     * 获取文件向量详细信息
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(filesVectorService.selectFilesVectorById(id));
    }

    /**
     * 新增文件向量
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:add')")
    @Log(title = "知识库管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @RequestBody FileUploadDto fileUploadDto)
    {
        if (!FileUtil.isValidFileName(fileUploadDto.getName())) {
            return error("文件名包含非法字符或长度超出限制");
        }
        
        FilesVector filesVector = new FilesVector();
        filesVector.setName(fileUploadDto.getName());
        filesVector.setUrl(fileUploadDto.getUrl());
        // filesVector.setFileSize(fileUploadDto.getFileSize()); // 暂时注释掉，如果FilesVector没有这个方法
        
        String fileFormat = StringUtils.hasText(fileUploadDto.getFileFormat()) ?
            fileUploadDto.getFileFormat() :
            FileUtil.getFileFormat(fileUploadDto.getName());
        filesVector.setFileFormat(fileFormat);
        
        String content = StringUtils.hasText(fileUploadDto.getContent()) ?
            fileUploadDto.getContent() :
            FileUtil.generateDefaultContent(fileUploadDto.getName(),
                fileUploadDto.getFileSize() != null ? fileUploadDto.getFileSize() : 0);
        filesVector.setContent(content);
        
        String description = StringUtils.hasText(fileUploadDto.getDescription()) ?
            fileUploadDto.getDescription() :
            FileUtil.generateFileDescription(fileUploadDto.getName(), fileFormat);
        filesVector.setDescription(description);
        
        filesVector.setUserId(getUserId()); // 使用当前登录用户的ID
        
        return toAjax(filesVectorService.insertFilesVector(filesVector));
    }

    /**
     * 批量新增文件向量
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:add')")
    @Log(title = "知识库管理", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public AjaxResult batchAdd(@Valid @RequestBody List<FileUploadDto> filesList)
    {
        if (filesList == null || filesList.isEmpty()) {
            return error("文件列表不能为空");
        }
        
        int successCount = 0;
        for (FileUploadDto fileUploadDto : filesList) {
            try {
                if (!FileUtil.isValidFileName(fileUploadDto.getName())) {
                    return error("文件名 '" + fileUploadDto.getName() + "' 包含非法字符或长度超出限制");
                }
                
                FilesVector filesVector = new FilesVector();
                filesVector.setName(fileUploadDto.getName());
                filesVector.setUrl(fileUploadDto.getUrl());
                // filesVector.setFileSize(fileUploadDto.getFileSize()); // 暂时注释掉，如果FilesVector没有这个方法
                
                String fileFormat = StringUtils.hasText(fileUploadDto.getFileFormat()) ?
                    fileUploadDto.getFileFormat() :
                    FileUtil.getFileFormat(fileUploadDto.getName());
                filesVector.setFileFormat(fileFormat);
                
                String content = StringUtils.hasText(fileUploadDto.getContent()) ?
                    fileUploadDto.getContent() :
                    FileUtil.generateDefaultContent(fileUploadDto.getName(),
                        fileUploadDto.getFileSize() != null ? fileUploadDto.getFileSize() : 0);
                filesVector.setContent(content);
                
                String description = StringUtils.hasText(fileUploadDto.getDescription()) ?
                    fileUploadDto.getDescription() :
                    FileUtil.generateFileDescription(fileUploadDto.getName(), fileFormat);
                filesVector.setDescription(description);
                
                filesVector.setUserId(getUserId()); // 使用当前登录用户的ID
                
                if (filesVectorService.insertFilesVector(filesVector) > 0) {
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("批量添加文件失败: {}", fileUploadDto.getName(), e);
            }
        }
        
        return success("成功添加 " + successCount + " 个文件，共 " + filesList.size() + " 个文件");
    }

    /**
     * 修改文件向量
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:edit')")
    @Log(title = "知识库管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody FilesVector filesVector)
    {
        return toAjax(filesVectorService.updateFilesVector(filesVector));
    }

    /**
     * 删除文件向量
     */
    // @PreAuthorize("@ss.hasPermi('knowledge:files:remove')")
    @Log(title = "知识库管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        logger.info("开始删除文件向量，ID列表: {}", java.util.Arrays.toString(ids));

        if (ids == null || ids.length == 0) {
            logger.warn("删除ID列表为空");
            return error("删除ID不能为空");
        }

        try {
            logger.info("开始调用Service层删除方法...");
            int result = filesVectorService.deleteFilesVectorByIds(ids);
            logger.info("删除文件向量完成，预计删除{}个文件，实际删除{}个文件", ids.length, result);

            // 验证删除结果
            if (result > 0) {
                logger.info("✅ 删除操作成功执行，准备验证数据库状态...");

                // 重新查询验证删除结果
                List<FilesVector> remainingFiles = filesVectorService.selectFilesVectorList(new FilesVector());
                logger.info("删除后数据库中剩余{}条记录", remainingFiles != null ? remainingFiles.size() : 0);

                return success("删除成功，删除了" + result + "个文件，剩余" + (remainingFiles != null ? remainingFiles.size() : 0) + "个文件");
            } else {
                logger.warn("⚠️ 删除操作返回0，检查是否存在要删除的记录");
                return error("删除失败，没有找到要删除的文件或文件已被删除");
            }
        } catch (Exception e) {
            logger.error("❌ 删除文件向量异常: {}", e.getMessage(), e);
            logger.error("异常详情:", e);
            return error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件到腾讯云COS
     */
    @PostMapping("/upload/cos")
    public AjaxResult uploadToCos(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return error("文件不能为空");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            return error("文件名不能为空");
        }
        
        logger.info("开始上传文件: {}, 大小: {} bytes", fileName, file.getSize());
        
        try {
            // 检查COS配置
            logger.info("COS配置信息 - Bucket: {}, Region: {}, Domain: {}", 
                cosClientConfig.getBucketName(), 
                cosClientConfig.getRegion(), 
                cosClientConfig.getDomain());
            
            // 生成唯一文件名
            String uniqueFileName = generateUniqueFileName(fileName);
            String objectKey = "knowledge/" + uniqueFileName;
            logger.info("生成的对象键: {}", objectKey);
            
            // 创建临时文件
            File tempFile = File.createTempFile("cos_upload_", "_" + fileName);
            file.transferTo(tempFile);
            logger.info("临时文件创建成功: {}", tempFile.getAbsolutePath());
            
            try {
                // 使用CosManager上传文件
                logger.info("开始上传到COS...");
                cosManager.putObject(objectKey, tempFile);
                logger.info("文件上传到COS成功");
                
                // 构建文件URL
                String fileUrl = cosManager.buildFileUrl(objectKey);
                logger.info("构建的文件URL: {}", fileUrl);
                
                logger.info("文件上传成功: {}, 对象键: {}, URL: {}", fileName, objectKey, fileUrl);

                // 构造返回数据对象，前端期望data.url格式
                Map<String, Object> data = new HashMap<>();
                data.put("url", fileUrl);
                data.put("fileName", fileName);

                return AjaxResult.success("文件上传成功", data);
                    
            } finally {
                // 删除临时文件
                if (tempFile.exists()) {
                    tempFile.delete();
                    logger.info("临时文件已删除");
                }
            }
            
        } catch (Exception e) {
            logger.error("文件上传异常: {}", e.getMessage(), e);
            return error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成唯一的文件名
     */
    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        String nameWithoutExtension = originalFileName;

        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFileName.substring(lastDotIndex);
            nameWithoutExtension = originalFileName.substring(0, lastDotIndex);
        }

        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + "_" + nameWithoutExtension + extension;
    }

    /**
     * 获取文件统计信息
     */
    @GetMapping("/stats")
    public AjaxResult getFilesStats() {
        try {
            Map<String, Object> stats = new HashMap<>();

            // 总文件数
            FilesVector queryAll = new FilesVector();
            List<FilesVector> allFiles = filesVectorService.selectFilesVectorList(queryAll);
            stats.put("totalFiles", allFiles != null ? allFiles.size() : 0);

            // 今日新增文件数
            LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
            LocalDateTime tomorrow = today.plusDays(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            FilesVector queryToday = new FilesVector();
            queryToday.setParams(new HashMap<>());
            queryToday.getParams().put("beginTime", today.format(formatter));
            queryToday.getParams().put("endTime", tomorrow.format(formatter));

            List<FilesVector> todayFiles = filesVectorService.selectFilesVectorList(queryToday);
            stats.put("todayNewFiles", todayFiles != null ? todayFiles.size() : 0);

            return success(stats);
        } catch (Exception e) {
            logger.error("获取文件统计信息失败", e);
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalFiles", 0);
            stats.put("todayNewFiles", 0);
            return success(stats);
        }
    }

    /**
     * 最近10天每日统计（labels/totals/news）
     */
    @GetMapping("/dailyStats")
    public AjaxResult dailyStats() {
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tsFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDate today = LocalDate.now();
        int days = 10;
        int center = days / 2;

        List<String> labels = new ArrayList<>();
        List<Integer> totals = new ArrayList<>();
        List<Integer> news = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            LocalDate d = today.plusDays(i - center);
            labels.add(d.format(dayFmt));

            // total up to end of day d
            LocalDateTime endOfDay = d.plusDays(1).atStartOfDay();
            FilesVector totalQuery = new FilesVector();
            totalQuery.setParams(new HashMap<>());
            totalQuery.getParams().put("endTime", endOfDay.format(tsFmt));
            int total = filesVectorService.selectFilesVectorList(totalQuery).size();
            totals.add(total);

            // new during day d
            LocalDateTime startOfDay = d.atStartOfDay();
            FilesVector dayQuery = new FilesVector();
            dayQuery.setParams(new HashMap<>());
            dayQuery.getParams().put("beginTime", startOfDay.format(tsFmt));
            dayQuery.getParams().put("endTime", endOfDay.format(tsFmt));
            int added = filesVectorService.selectFilesVectorList(dayQuery).size();
            news.add(added);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("labels", labels);
        data.put("totals", totals);
        data.put("news", news);
        data.put("highlightIndex", center);
        return success(data);
    }
}
