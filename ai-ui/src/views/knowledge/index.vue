<template>
  <div class="app-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>知识库管理</h2>
             <!-- <div class="header-actions">
         <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增文件</el-button>
         <el-button type="info" icon="el-icon-view" @click="handleTestPreview">测试预览</el-button>
       </div> -->
    </div>

    <!-- 隐藏的文件输入框 -->
    <input
      ref="fileInput"
      type="file"
      multiple
      accept="*/*"
      style="display: none"
      @change="handleDesktopFileSelect"
    />

    <!-- 筛选区 -->
    <div class="filter-section">
      <el-row :gutter="20" class="filter-row">
        <el-col :span="6">
          <el-select 
            v-model="filterParams.fileFormat" 
            placeholder="选择文件格式" 
            clearable
            @change="handleFilterChange"
          >
            <el-option label="全部" value=""></el-option>
            <el-option label="Markdown" value="MD"></el-option>
            <el-option label="PDF" value="PDF"></el-option>
            <el-option label="Word" value="DOC"></el-option>
            <el-option label="Excel" value="XLS"></el-option>
            <el-option label="图片" value="JPG"></el-option>
            <el-option label="代码" value="JAVA"></el-option>
          </el-select>
        </el-col>
        
                 <el-col :span="6">
           <el-select 
             v-model="filterParams.userId" 
             placeholder="选择创建者" 
             clearable
             @change="handleFilterChange"
           >
             <el-option label="全部" value=""></el-option>
             <el-option 
               :key="currentUserId" 
               :label="currentUserName" 
               :value="currentUserId"
             ></el-option>
           </el-select>
         </el-col>
        
        <el-col :span="8">
          <el-date-picker
            v-model="filterParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            @change="handleFilterChange"
          />
        </el-col>
        
        <el-col :span="4">
          <el-button @click="resetFilter">重置筛选</el-button>
        </el-col>
      </el-row>
       
      <el-row :gutter="20" class="filter-row">
        <el-col :span="12">
          <el-button type="primary" icon="el-icon-upload" @click="handleSelectFromDesktop">上传文件</el-button>
          <el-button 
            type="danger" 
            icon="el-icon-delete" 
            :disabled="selectedFiles.length === 0"
            @click="handleBatchDelete"
          >
            批量删除 ({{ selectedFiles.length }})
          </el-button>
        </el-col>
        
        <el-col :span="12" class="text-right">
          <el-radio-group v-model="viewMode" @change="handleViewModeChange">
            <el-radio-button label="list">
              <i class="el-icon-menu"></i> 列表视图
            </el-radio-button>
            <el-radio-button label="card">
              <i class="el-icon-picture"></i> 卡片视图
            </el-radio-button>
          </el-radio-group>
        </el-col>
      </el-row>
    </div>

    <!-- 列表视图 -->
    <div v-if="viewMode === 'list'" class="list-view">
      <!-- 空状态提示 -->
      <div v-if="!loading && fileList.length === 0" class="empty-state">
        <el-empty description="暂无文件数据">
          <el-button type="primary" @click="handleAdd">添加第一个文件</el-button>
        </el-empty>
      </div>
      
      <el-table
        v-else
        v-loading="loading"
        :data="fileList"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        @sort-change="handleSortChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
                 <el-table-column prop="name" label="文件名称" min-width="150" sortable="custom">
           <template slot-scope="scope">
             <el-link type="primary" @click="handleView(scope.row)">{{ scope.row.name }}</el-link>
           </template>
         </el-table-column>
         <el-table-column prop="fileFormat" label="文件格式" width="100">
           <template slot-scope="scope">
             <el-tag :type="getFileFormatTagType(scope.row.fileFormat)">
               {{ scope.row.fileFormat }}
             </el-tag>
           </template>
         </el-table-column>
         <el-table-column prop="userId" label="创建者" width="120">
           <template slot-scope="scope">
             <el-avatar :size="24" :src="getUserAvatar(scope.row.userId)"></el-avatar>
             <span style="margin-left: 8px;">{{ getUserName(scope.row.userId) }}</span>
           </template>
         </el-table-column>
         <el-table-column prop="createTime" label="创建时间" width="180" sortable="custom">
           <template slot-scope="scope">
             {{ parseTime(scope.row.createTime) }}
           </template>
         </el-table-column>
         <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handlePreview(scope.row)">预览</el-button>
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 卡片视图 -->
    <div v-if="viewMode === 'card'" class="card-view">
      <!-- 空状态提示 -->
      <div v-if="!loading && fileList.length === 0" class="empty-state">
        <el-empty description="暂无文件数据">
          <el-button type="primary" @click="handleAdd">添加第一个文件</el-button>
        </el-empty>
      </div>
      
      <el-row v-else :gutter="20">
        <el-col 
          v-for="file in fileList" 
          :key="file.id" 
          :xs="24" 
          :sm="12" 
          :md="8" 
          :lg="6" 
          :xl="4"
        >
          <div class="file-card" @mouseenter="file.showActions = true" @mouseleave="file.showActions = false" @click="handlePreview(file)">
            <div class="file-thumbnail">
              <img v-if="isImageFile(file.fileFormat)" :src="file.url" :alt="file.name" />
              <div v-else class="file-icon">
                <i :class="getFileIcon(file.fileFormat)"></i>
              </div>
            </div>
            <div class="file-info">
              <div class="file-name" :title="file.name">
                {{ file.name }}
                <i class="el-icon-view click-hint" title="点击预览文件"></i>
              </div>
              <div class="file-meta">
                <el-tag :type="getFileFormatTagType(file.fileFormat)" size="mini">
                  {{ file.fileFormat }}
                </el-tag>
                <span class="file-time">{{ parseTime(file.createTime) }}</span>
              </div>
              <div class="file-creator">
                <el-avatar :size="20" :src="getUserAvatar(file.userId)"></el-avatar>
                <span>{{ getUserName(file.userId) }}</span>
              </div>
            </div>
            <div v-show="file.showActions" class="file-actions" @click.stop>
              <el-button size="mini" @click="handlePreview(file)">预览</el-button>
              <el-button size="mini" @click="handleEdit(file)">编辑</el-button>
              <el-button size="mini" type="danger" @click="handleDelete(file)">删除</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 文件编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="文件名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入文件名称" />
        </el-form-item>
        <el-form-item label="文件格式" prop="fileFormat">
          <el-select v-model="form.fileFormat" placeholder="请选择文件格式" @change="handleFormatChange">
            <el-option label="Markdown" value="MD"></el-option>
            <el-option label="PDF" value="PDF"></el-option>
            <el-option label="Word" value="DOC"></el-option>
            <el-option label="Excel" value="XLS"></el-option>
            <el-option label="图片" value="JPG"></el-option>
            <el-option label="代码" value="JAVA"></el-option>
            <el-option label="其他" value="OTHER"></el-option>
          </el-select>
        </el-form-item>
                 <el-form-item label="文件上传" prop="file" v-if="!form.id">
                     <el-upload
            ref="upload"
            :action="uploadAction"
            :auto-upload="false"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :file-list="uploadFileList"
            :limit="1"
            accept="*/*"
            drag
           >
             <i class="el-icon-upload"></i>
             <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
             <div class="el-upload__tip" slot="tip">支持任意格式文件，文件大小不超过100MB</div>
           </el-upload>
         </el-form-item>
         
         <!-- 编辑模式下的文件替换 -->
         <el-form-item label="文件替换" prop="file" v-if="form.id">
           <div class="file-replace-section">
             <div class="current-file-info">
               <i class="el-icon-document"></i>
               <span class="current-file-name">{{ form.name }}</span>
               <el-tag size="mini" type="info">{{ form.fileFormat }}</el-tag>
             </div>
             <div class="file-replace-actions">
               <el-button size="mini" type="primary" @click="showFileReplace = true">
                 <i class="el-icon-upload"></i> 替换文件
               </el-button>
               <el-button size="mini" @click="downloadCurrentFile">
                 <i class="el-icon-download"></i> 下载
               </el-button>
             </div>
           </div>
           
           <!-- 文件替换对话框 -->
           <el-dialog title="替换文件" :visible.sync="showFileReplace" width="500px" append-to-body>
             <div class="file-replace-dialog">
               <p class="replace-tip">选择新文件将替换当前文件，原文件将被删除</p>
                             <el-upload
                ref="replaceUpload"
                :action="uploadAction"
                :auto-upload="false"
                :on-change="handleReplaceFileChange"
                :on-remove="handleReplaceFileRemove"
                :file-list="replaceFileList"
                :limit="1"
                accept="*/*"
                drag
               >
                 <i class="el-icon-upload"></i>
                 <div class="el-upload__text">将新文件拖到此处，或<em>点击上传</em></div>
                 <div class="el-upload__tip" slot="tip">支持任意格式文件，文件大小不超过100MB</div>
               </el-upload>
             </div>
             <div slot="footer" class="dialog-footer">
               <el-button @click="showFileReplace = false">取 消</el-button>
               <el-button type="primary" @click="confirmFileReplace">确 定</el-button>
             </div>
           </el-dialog>
         </el-form-item>
        
         <el-form-item label="文件URL" prop="url">
           <el-input v-model="form.url" placeholder="文件上传后自动生成，或手动输入文件URL" />
         </el-form-item>
        
        <!-- Markdown内容编辑 -->
        <el-form-item v-if="form.fileFormat === 'MD'" label="文件内容" prop="content">
          <div class="markdown-editor">
            <div class="editor-toolbar">
              <el-button size="mini" @click="insertMarkdown('**', '**')">粗体</el-button>
              <el-button size="mini" @click="insertMarkdown('*', '*')">斜体</el-button>
              <el-button size="mini" @click="insertMarkdown('### ', '')">标题</el-button>
              <el-button size="mini" @click="insertMarkdown('- ', '')">列表</el-button>
              <el-button size="mini" @click="insertMarkdown('[', '](url)')">链接</el-button>
              <el-button size="mini" @click="insertMarkdown('![', '](image-url)')">图片</el-button>
              <el-button size="mini" @click="insertMarkdown('```\n', '\n```')">代码块</el-button>
            </div>
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="15"
              placeholder="请输入Markdown内容..."
              class="markdown-textarea"
            />
            <div class="preview-toggle">
              <el-button size="mini" @click="showPreview = !showPreview">
                {{ showPreview ? '隐藏预览' : '显示预览' }}
              </el-button>
            </div>
            <!-- Markdown预览 -->
            <div v-if="showPreview" class="markdown-preview">
              <div class="preview-header">
                <span>预览效果</span>
              </div>
              <div class="preview-content" v-html="markdownPreview"></div>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item label="文件描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入文件描述（可选）" 
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>

         <!-- 文件选择预览对话框 -->
     <el-dialog title="文件预览" :visible.sync="desktopFileDialogVisible" width="800px" append-to-body>
       <div class="desktop-file-preview">
         <div class="preview-header">
           <h4>已选择的文件 ({{ desktopFileList.length }})</h4>
           <p class="preview-tip">请确认要添加到知识库的文件信息</p>
         </div>
         
         <div class="file-preview-list">
           <div 
             v-for="file in desktopFileList" 
             :key="file.id" 
             class="file-preview-item"
           >
             <div class="file-info">
               <div class="file-icon">
                 <i :class="getSystemFileIcon(file.type)"></i>
               </div>
               <div class="file-details">
                 <div class="file-name">{{ file.name }}</div>
                 <div class="file-meta">
                   <span class="file-size">{{ formatFileSize(file.size) }}</span>
                   <el-tag :type="getSystemFileTagType(file.type)" size="mini">
                     {{ getSystemFileTypeName(file.type) }}
                   </el-tag>
                 </div>
               </div>
             </div>
             <div class="file-actions">
               <el-button 
                 size="mini" 
                 type="danger" 
                 icon="el-icon-delete"
                 @click="removeDesktopFile(file)"
               >
                 移除
               </el-button>
             </div>
           </div>
         </div>
         
         <div class="preview-footer">
           <p class="file-tip">
             <i class="el-icon-info"></i>
             提示：文件将被添加到知识库中，支持预览、编辑等操作
           </p>
         </div>
       </div>
       <div slot="footer" class="dialog-footer">
         <el-button @click="desktopFileDialogVisible = false">取 消</el-button>
         <el-button 
           type="primary" 
           :disabled="desktopFileList.length === 0"
           @click="confirmAddDesktopFiles"
         >
           确认添加 ({{ desktopFileList.length }})
         </el-button>
       </div>
     </el-dialog>

     
  </div>
</template>

<script>
import { listFiles, getFiles, addFiles, updateFiles, delFiles, uploadFileToCos } from "@/api/knowledge/files";
// import { searchSystemFiles as searchSystemFilesAPI } from "@/api/system/files";
import { parseTime } from "@/utils/ruoyi";
import Pagination from "@/components/Pagination";

export default {
  name: "KnowledgeManagement",
  components: {
    Pagination
  },
  data() {
    return {
      // 文件列表相关
      loading: false,
      fileList: [],
      total: 0,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        fileFormat: undefined,
        userId: undefined,
        dateRange: undefined,
        orderByColumn: undefined,
        isAsc: undefined
      },
      
      // 筛选参数
      filterParams: {
        fileFormat: '',
        userId: '',
        dateRange: []
      },
      
      // 视图模式
      viewMode: 'list',
      
      // 选中的文件
      selectedFiles: [],
      
             // 用户列表 - 使用当前登录用户信息
       userList: [],
      
      // 编辑相关
      dialogVisible: false,
      dialogTitle: "",
      form: {
        id: undefined,
        name: "",
        fileFormat: "",
        url: "",
        content: "",
        description: ""
      },
      rules: {
        name: [
          { required: true, message: "文件名称不能为空", trigger: "blur" }
        ],
        fileFormat: [
          { required: true, message: "请选择文件格式", trigger: "change" }
        ],
        url: [
          { required: true, message: "文件URL不能为空", trigger: "blur" }
        ]
      },
      
      // Markdown预览相关
      showPreview: false,
      
                    // 桌面文件选择相关
        desktopFileDialogVisible: false,
        desktopFileList: [],
        
        // 文件上传相关
        uploadFileList: [],
        currentUploadFile: null,
        showFileReplace: false,
        replaceFileList: []
    };
  },
     created() {
     this.getList();
   },
   computed: {
     // 当前用户ID
     currentUserId() {
       return this.$store.getters.id;
     },
     // 当前用户名
     currentUserName() {
       return this.$store.getters.name;
     },
         // 当前用户头像
    currentUserAvatar() {
      return this.$store.getters.avatar;
    },
    // 上传API端点
    uploadAction() {
      return process.env.VUE_APP_BASE_API + '/knowledge/files/upload/cos';
    }
   },
  methods: {
    // 获取文件列表
    getList() {
      this.loading = true;
      listFiles(this.queryParams).then(response => {
        console.log('API响应:', response); // 添加调试日志
        if (response && response.rows) {
          this.fileList = response.rows;
          this.total = response.total || 0;
        } else {
          this.fileList = [];
          this.total = 0;
          console.warn('API响应格式不正确:', response);
        }
        this.loading = false;
      }).catch(error => {
        console.error('获取文件列表失败:', error);
        this.loading = false;
        this.$message.error('获取文件列表失败');
      });
    },
    
         // 新增文件
     handleAdd() {
       this.dialogTitle = "新增文件";
       this.form = {
         id: undefined,
         name: "",
         fileFormat: "",
         url: "",
         content: "",
         description: "",
         userId: this.currentUserId // 设置当前用户为创建者
       };
       this.showPreview = false;
       this.uploadFileList = [];
       this.currentUploadFile = null;
       this.dialogVisible = true;
     },
    
         // 编辑文件
     handleEdit(row) {
       this.dialogTitle = "编辑文件";
       this.form = Object.assign({}, row);
       if (!this.form.content) {
         this.form.content = '';
       }
       if (!this.form.description) {
         this.form.description = '';
       }
       this.showPreview = false;
       this.uploadFileList = [];
       this.currentUploadFile = null;
       this.dialogVisible = true;
     },
    
    // 查看文件
    handleView(row) {
      window.open(row.url, '_blank');
    },
    
    // 删除文件
    handleDelete(row) {
      this.$confirm('确认删除该文件吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        delFiles(row.id).then(() => {
          this.$message.success("删除成功");
          this.getList();
        });
      });
    },
    
    // 文件选择变化
    handleSelectionChange(selection) {
      this.selectedFiles = selection;
    },
    
    // 筛选变化
    handleFilterChange() {
      this.queryParams.fileFormat = this.filterParams.fileFormat;
      this.queryParams.userId = this.filterParams.userId;
      if (this.filterParams.dateRange && this.filterParams.dateRange.length === 2) {
        this.queryParams.dateRange = this.filterParams.dateRange;
      }
      this.queryParams.pageNum = 1;
      this.getList();
    },
    
    // 重置筛选
    resetFilter() {
      this.filterParams = {
        fileFormat: '',
        userId: '',
        dateRange: []
      };
      this.queryParams.fileFormat = undefined;
      this.queryParams.userId = undefined;
      this.queryParams.dateRange = undefined;
      this.queryParams.pageNum = 1;
      this.getList();
    },
    
    // 视图模式切换
    handleViewModeChange(mode) {
      this.viewMode = mode;
    },
    
    // 排序变化
    handleSortChange({ column, prop, order }) {
      this.queryParams.orderByColumn = prop;
      this.queryParams.isAsc = order === 'ascending' ? 'asc' : 'desc';
      this.getList();
    },
    
    // 批量删除
    handleBatchDelete() {
      if (this.selectedFiles.length === 0) {
        this.$message.warning('请选择要删除的文件');
        return;
      }
      
      this.$confirm(`确认删除选中的 ${this.selectedFiles.length} 个文件吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const ids = this.selectedFiles.map(file => file.id);
        delFiles(ids).then(() => {
          this.$message.success("批量删除成功");
          this.selectedFiles = [];
          this.getList();
        });
      });
    },
    
         // 预览文件
     handlePreview(file) {
       console.log('预览文件:', file); // 添加调试日志
       
       if (this.isImageFile(file.fileFormat)) {
         // 图片文件预览
         this.$alert(`<img src="${file.url}" style="max-width: 100%;" />`, file.name, {
           dangerouslyUseHTMLString: true,
           customClass: 'image-preview-dialog'
         });
       } else if (file.fileFormat === 'MD' || file.fileFormat === 'TXT') {
         // Markdown和文本文件预览
         this.showContentPreview(file);
       } else if (file.content) {
         // 有内容的文件预览
         this.showContentPreview(file);
       } else {
         // 其他文件类型，尝试打开URL
         if (file.url && file.url !== 'file://' + file.name) {
           window.open(file.url, '_blank');
         } else {
           this.$message.warning('该文件类型暂不支持预览，请下载后查看');
         }
       }
     },
     
           // 显示内容预览对话框
      showContentPreview(file) {
        let content = file.content || '';
        let title = file.name;
        
        console.log('预览文件:', file);
        console.log('原始内容:', content);
        
        // 如果没有内容，显示提示信息
        if (!content || content.trim() === '') {
          content = '<div class="no-content">该文件暂无内容或内容为空</div>';
        } else {
          // 如果是Markdown文件，转换为HTML
          if (file.fileFormat === 'MD' || file.name.endsWith('.md')) {
            console.log('处理Markdown文件，fileFormat:', file.fileFormat, '文件名:', file.name);
            content = this.parseMarkdown(content);
            console.log('解析后的HTML:', content);
          } else if (file.fileFormat === 'TXT') {
            // 纯文本文件，保持原样
            content = content.replace(/\n/g, '<br>');
          } else if (file.fileFormat === 'JAVA' || file.fileFormat === 'JS' || file.fileFormat === 'PY') {
            // 代码文件，使用代码块样式
            content = `<pre class="code-block"><code>${content.replace(/</g, '&lt;').replace(/>/g, '&gt;')}</code></pre>`;
          } else {
            // 其他文件类型，保持原样
            console.log('其他文件类型，fileFormat:', file.fileFormat);
            content = content.replace(/\n/g, '<br>');
          }
        }
       
               // 创建预览对话框
        this.$alert(content, title, {
          dangerouslyUseHTMLString: true,
          customClass: 'content-preview-dialog',
          showConfirmButton: false,
          showCancelButton: true,
          cancelButtonText: '关闭',
          closeOnClickModal: true,
          closeOnPressEscape: true,
          center: false,
          width: '90%',
          maxWidth: '1200px'
        });
        
        // 强制应用样式
        this.$nextTick(() => {
          const dialog = document.querySelector('.content-preview-dialog');
          if (dialog) {
            console.log('找到预览对话框，应用样式');
            dialog.style.setProperty('max-width', '95vw', 'important');
            dialog.style.setProperty('max-height', '90vh', 'important');
            dialog.style.setProperty('border-radius', '16px', 'important');
            dialog.style.setProperty('box-shadow', '0 20px 60px rgba(0,0,0,0.3)', 'important');
            dialog.style.setProperty('display', 'flex', 'important');
            dialog.style.setProperty('flex-direction', 'column', 'important');
            dialog.style.setProperty('margin', '0 auto', 'important');
            dialog.style.setProperty('position', 'relative', 'important');
            dialog.style.setProperty('top', '50%', 'important');
            dialog.style.setProperty('transform', 'translateY(-50%)', 'important');
          }
          
          // 确保内容区域可以滚动
          const content = dialog?.querySelector('.el-message-box__content');
          if (content) {
            content.style.setProperty('max-height', '70vh', 'important');
            content.style.setProperty('overflow-y', 'auto', 'important');
            content.style.setProperty('padding-right', '50px', 'important');
            content.style.setProperty('text-align', 'left', 'important');
            content.style.setProperty('display', 'block', 'important');
          }
        });
     },
    
    // 获取文件格式标签类型
    getFileFormatTagType(format) {
      const typeMap = {
        'MD': 'success',
        'PDF': 'danger',
        'DOC': 'primary',
        'XLS': 'success',
        'JPG': 'warning',
        'PNG': 'warning',
        'JAVA': 'info'
      };
      return typeMap[format] || 'info';
    },
    
    // 获取文件图标
    getFileIcon(format) {
      const iconMap = {
        'MD': 'el-icon-document-copy',
        'PDF': 'el-icon-document',
        'DOC': 'el-icon-document-copy',
        'XLS': 'el-icon-s-grid',
        'JPG': 'el-icon-picture',
        'PNG': 'el-icon-picture',
        'JAVA': 'el-icon-cpu'
      };
      return iconMap[format] || 'el-icon-document';
    },
    
    // 判断是否为图片文件
    isImageFile(format) {
      return ['JPG', 'PNG', 'GIF', 'BMP'].includes(format);
    },
    
         // 获取用户头像
     getUserAvatar(userId) {
       // 如果userId是当前用户ID或者是undefined，返回当前用户头像
       if (!userId || userId === this.$store.getters.id) {
         return this.$store.getters.avatar;
       }
       // 否则返回默认头像
       return 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png';
     },
     
     // 获取用户名
     getUserName(userId) {
       // 如果userId是当前用户ID或者是undefined，返回当前用户名
       if (!userId || userId === this.$store.getters.id) {
         return this.$store.getters.name;
       }
       // 否则返回默认用户名
       return '未知用户';
     },
    
    // 文件格式变化处理
    handleFormatChange(format) {
      if (format === 'MD') {
        if (this.form.name && !this.form.name.endsWith('.md')) {
          this.form.name = this.form.name + '.md';
        }
        this.form.content = '';
      }
    },
    
    // 插入Markdown语法
    insertMarkdown(prefix, suffix) {
      const textarea = this.$refs.form.$el.querySelector('.markdown-textarea textarea');
      if (textarea) {
        const start = textarea.selectionStart;
        const end = textarea.selectionEnd;
        const text = this.form.content;
        const before = text.substring(0, start);
        const selected = text.substring(start, end);
        const after = text.substring(end);
        
        this.form.content = before + prefix + selected + suffix + after;
        
        this.$nextTick(() => {
          const newStart = start + prefix.length;
          const newEnd = end + prefix.length;
          textarea.setSelectionRange(newStart, newEnd);
          textarea.focus();
        });
      }
    },
    
    // 获取Markdown预览HTML
    markdownPreview() {
      if (!this.form || !this.form.content) return '';
      return this.parseMarkdown(this.form.content);
    },
    
         // 增强的Markdown解析
     parseMarkdown(text) {
       if (!text || typeof text !== 'string') return '';
       
       console.log('开始解析Markdown:', text);
       let html = text;
       
       // 简化版本 - 先测试基本功能
       // 处理标题 (支持1-6级标题)
       html = html
         .replace(/^###### (.*$)/gim, '<h6>$1</h6>')
         .replace(/^##### (.*$)/gim, '<h5>$1</h5>')
         .replace(/^#### (.*$)/gim, '<h4>$1</h4>')
         .replace(/^### (.*$)/gim, '<h3>$1</h3>')
         .replace(/^## (.*$)/gim, '<h2>$1</h2>')
         .replace(/^# (.*$)/gim, '<h1>$1</h1>');
       
       console.log('标题处理后的HTML:', html);
       
       // 处理粗体 (**bold**)
       html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
       
       // 处理斜体 (*italic*)
       html = html.replace(/\*(.*?)\*/g, '<em>$1</em>');
       
       // 处理段落 - 简单版本
       const lines = html.split('\n');
       const processedLines = [];
       
       for (let i = 0; i < lines.length; i++) {
         const line = lines[i].trim();
         
         if (line === '') {
           processedLines.push('<br>');
         } else if (line.startsWith('<')) {
           // 已经是HTML标签，直接添加
           processedLines.push(line);
         } else {
           // 普通文本，包装在段落中
           processedLines.push(`<p class="markdown-paragraph">${line}</p>`);
         }
       }
       
       html = processedLines.join('\n');
       
       console.log('Markdown解析完成，结果:', html);
       return html;
     },
    


         // 选择文件
     handleSelectFromDesktop() {
       this.$refs.fileInput.click();
     },
    
         // 处理文件选择
     handleDesktopFileSelect(event) {
       const files = Array.from(event.target.files);
       if (files.length === 0) return;
       
       // 显示文件预览对话框
       this.showDesktopFilePreview(files);
       
       // 清空选择，允许重复选择同一文件
       event.target.value = '';
     },
    
         // 显示文件预览
     showDesktopFilePreview(files) {
       const fileList = files.map(file => ({
         id: Date.now() + Math.random(), // 生成唯一ID
         name: file.name,
         size: file.size,
         type: this.getFileTypeFromExtension(file.name),
         file: file, // 保存原始文件对象
         path: file.name, // 使用文件名作为路径
         modifiedTime: new Date(file.lastModified)
       }));
       
       this.desktopFileList = fileList;
       this.desktopFileDialogVisible = true;
     },
    
    // 根据文件扩展名获取文件类型
    getFileTypeFromExtension(filename) {
      const ext = filename.toLowerCase().split('.').pop();
      if (['doc', 'docx', 'pdf', 'txt', 'rtf'].includes(ext)) return 'document';
      if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'svg'].includes(ext)) return 'image';
      if (['mp4', 'avi', 'mov', 'wmv', 'flv'].includes(ext)) return 'video';
      if (['mp3', 'wav', 'flac', 'aac'].includes(ext)) return 'audio';
      if (['md'].includes(ext)) return 'markdown';
      if (['java', 'js', 'py', 'cpp', 'c', 'html', 'css', 'sql'].includes(ext)) return 'code';
      return 'other';
    },
    
    
    
    
    

    

    

    
         
     
     // 移除文件
     removeDesktopFile(file) {
       const index = this.desktopFileList.findIndex(f => f.id === file.id);
       if (index > -1) {
         this.desktopFileList.splice(index, 1);
       }
     },
     
     // 确认添加文件
     confirmAddDesktopFiles() {
       if (this.desktopFileList.length === 0) {
         this.$message.warning('请选择要添加的文件');
         return;
       }
       
       // 将文件添加到知识库
       this.addDesktopFilesToKnowledge();
       
       this.desktopFileDialogVisible = false;
       this.desktopFileList = [];
     },
     
                         // 将文件添加到知识库
          async addDesktopFilesToKnowledge() {
            try {
              this.$message.info('正在上传文件到腾讯云...');
              
              for (const file of this.desktopFileList) {
                try {
                  // 创建FormData对象
                  const formData = new FormData();
                  formData.append('file', file.file);
                  formData.append('fileName', file.name);
                  formData.append('fileType', file.type);
                  
                  // 上传文件到腾讯云
                  const uploadResponse = await uploadFileToCos(formData);
                  
                  if (uploadResponse && uploadResponse.data && uploadResponse.data.url) {
                    // 获取文件内容
                    const content = await this.getFileContentFromFile(file.file);
                    
                    // 构造文件对象，使用腾讯云返回的URL
                    const fileData = {
                      name: file.name,
                      fileFormat: this.getFileFormatFromType(file.type),
                      url: uploadResponse.data.url, // 使用腾讯云返回的URL
                      description: `从文件导入: ${file.name}`,
                      content: content,
                      userId: this.currentUserId // 设置当前用户为创建者
                    };
                    
                    // 添加到知识库
                    await addFiles(fileData);
                    this.$message.success(`文件 ${file.name} 上传成功`);
                  } else {
                    throw new Error('上传响应格式错误，未获取到文件URL');
                  }
                } catch (uploadError) {
                  console.error(`文件 ${file.name} 上传失败:`, uploadError);
                  this.$message.error(`文件 ${file.name} 上传失败: ${uploadError.message || '未知错误'}`);
                }
              }
              
              this.$message.success('所有文件处理完成');
              this.getList(); // 刷新知识库列表
            } catch (error) {
              console.error('添加文件到知识库失败:', error);
              this.$message.error('添加文件到知识库失败');
            }
          },
     
     // 从文件对象读取内容（仅适用于文本文件）
     getFileContentFromFile(file) {
       return new Promise((resolve) => {
         if (file.type.startsWith('text/') || file.name.endsWith('.md') || file.name.endsWith('.txt')) {
           const reader = new FileReader();
           reader.onload = (e) => {
             resolve(e.target.result);
           };
           reader.readAsText(file);
         } else {
           resolve(`# ${file.name}\n\n这是从文件 ${file.name} 导入的内容。\n\n## 文件信息\n- 文件名: ${file.name}\n- 文件大小: ${this.formatFileSize(file.size)}\n- 导入时间: ${new Date().toLocaleString()}\n\n## 内容预览\n该文件类型不支持内容预览，请下载后查看。`);
         }
       });
     },
    
    // 根据文件类型获取文件格式
    getFileFormatFromType(type) {
      const formatMap = {
        'document': 'DOC',
        'image': 'JPG',
        'video': 'MP4',
        'audio': 'MP3',
        'markdown': 'MD',
        'code': 'JAVA',
        'other': 'OTHER'
      };
      return formatMap[type] || 'OTHER';
    },
    
         // 获取文件内容（模拟）
     getFileContent(filePath) {
       // 实际项目中应该读取文件内容
       return `# ${filePath.split('/').pop()}\n\n这是从文件 ${filePath} 导入的内容。\n\n## 文件信息\n- 路径: ${filePath}\n- 导入时间: ${new Date().toLocaleString()}\n\n## 内容预览\n文件内容将在这里显示...`;
     },
    
         // 获取文件图标
     getSystemFileIcon(type) {
       const iconMap = {
         'document': 'el-icon-document',
         'image': 'el-icon-picture',
         'video': 'el-icon-video-camera',
         'audio': 'el-icon-headset',
         'markdown': 'el-icon-document-copy',
         'code': 'el-icon-cpu',
         'other': 'el-icon-document'
       };
       return iconMap[type] || 'el-icon-document';
     },
    
         // 获取文件标签类型
     getSystemFileTagType(type) {
       const tagMap = {
         'document': 'primary',
         'image': 'success',
         'video': 'warning',
         'audio': 'info',
         'markdown': 'success',
         'code': 'danger',
         'other': 'info'
       };
       return tagMap[type] || 'info';
     },
    
         // 获取文件类型名称
     getSystemFileTypeName(type) {
       const nameMap = {
         'document': '文档',
         'image': '图片',
         'video': '视频',
         'audio': '音频',
         'markdown': 'Markdown',
         'code': '代码',
         'other': '其他'
       };
       return nameMap[type] || '其他';
     },
    
    // 格式化文件大小
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    },
    
         // 提交表单
     async submitForm() {
       this.$refs["form"].validate(async (valid) => {
         if (valid) {
           console.log('提交表单数据:', this.form); // 添加调试日志
           
           try {
             if (this.form.id) {
               // 编辑模式 - 直接更新文件信息，不进行文件上传
               const response = await updateFiles(this.form);
               console.log('编辑响应:', response); // 添加调试日志
               this.$message.success("修改成功");
               this.dialogVisible = false;
               this.getList();
             } else {
               // 新增模式 - 如果有文件需要先上传
               if (this.currentUploadFile) {
                 this.$message.info('正在上传文件到腾讯云...');
                 
                 // 先上传文件到腾讯云
                 const cloudUrl = await this.uploadFileToCloud(this.currentUploadFile);
                 this.form.url = cloudUrl;
                 
                 this.$message.success('文件上传成功');
               }
               
               // 保存文件信息到知识库
               const response = await addFiles(this.form);
               console.log('新增响应:', response); // 添加调试日志
               this.$message.success("新增成功");
               this.dialogVisible = false;
               this.getList();
             }
           } catch (error) {
             console.error('操作失败:', error); // 添加错误日志
             this.$message.error("操作失败: " + (error.message || '未知错误'));
           }
         }
       });
     },
    
         // 测试预览功能
     handleTestPreview() {
       const testFile = {
         name: '测试Markdown文件.md',
         fileFormat: 'MD',
         content: `# 测试Markdown文件

这是一个用于测试预览功能的Markdown文件。

## 功能特性

- **粗体文本** 和 *斜体文本*
- ~~删除线文本~~
- \`行内代码\`

## 代码示例

\`\`\`javascript
function hello() {
  console.log('Hello, World!');
  return 'Hello from Markdown!';
}
\`\`\`

## 链接和图片

- [访问GitHub](https://github.com)
- ![示例图片](https://via.placeholder.com/300x200)

## 引用

> 这是一个引用块，用于展示引用样式。

## 列表

1. 有序列表项1
2. 有序列表项2
3. 有序列表项3

- 无序列表项1
- 无序列表项2
- 无序列表项3

---

*文件创建时间: ${new Date().toLocaleString()}*
`
       };
       
       this.showContentPreview(testFile);
     },
     
     // 时间格式化
     parseTime,
     
     // 文件上传相关方法
     handleFileChange(file, fileList) {
       this.uploadFileList = fileList;
       this.currentUploadFile = file.raw;
       // 自动设置文件名
       if (!this.form.name) {
         this.form.name = file.name;
       }
       // 自动设置文件格式
       if (!this.form.fileFormat) {
         this.form.fileFormat = this.getFileFormatFromType(this.getFileTypeFromExtension(file.name));
       }
     },
     
     handleFileRemove(file, fileList) {
       this.uploadFileList = fileList;
       this.currentUploadFile = null;
     },
     
     // 上传文件到腾讯云
     async uploadFileToCloud(file) {
       try {
         const formData = new FormData();
         formData.append('file', file);
         formData.append('fileName', file.name);
         formData.append('fileType', file.type);
         
         const response = await uploadFileToCos(formData);
         if (response && response.data) {
           return response.data.url || response.data;
         } else {
           throw new Error('上传响应格式错误');
         }
       } catch (error) {
         console.error('文件上传失败:', error);
         throw new Error(`文件上传失败: ${error.message || '未知错误'}`);
       }
     },
     
     // 处理文件替换
     handleReplaceFileChange(file, fileList) {
       this.replaceFileList = fileList;
       this.currentUploadFile = file.raw;
     },
     
     handleReplaceFileRemove(file, fileList) {
       this.replaceFileList = fileList;
       this.currentUploadFile = null;
     },
     
     // 确认文件替换
     async confirmFileReplace() {
       if (this.replaceFileList.length === 0) {
         this.$message.warning('请选择要替换的文件');
         return;
       }
       
       try {
         this.$message.info('正在上传新文件到腾讯云...');
         
         // 上传新文件到腾讯云
         const cloudUrl = await this.uploadFileToCloud(this.currentUploadFile);
         
         // 更新表单中的URL
         this.form.url = cloudUrl;
         
         // 自动设置文件名和格式
         if (this.currentUploadFile) {
           this.form.name = this.currentUploadFile.name;
           this.form.fileFormat = this.getFileFormatFromType(this.getFileTypeFromExtension(this.currentUploadFile.name));
         }
         
         this.$message.success('文件替换成功');
         this.showFileReplace = false;
         this.replaceFileList = [];
         this.currentUploadFile = null;
         
       } catch (error) {
         console.error('文件替换失败:', error);
         this.$message.error('文件替换失败: ' + (error.message || '未知错误'));
       }
     },
     
     // 下载当前文件
     downloadCurrentFile() {
       if (this.form.url) {
         // 创建一个临时的a标签来下载文件
         const link = document.createElement('a');
         link.href = this.form.url;
         link.download = this.form.name || 'download';
         document.body.appendChild(link);
         link.click();
         document.body.removeChild(link);
       } else {
         this.$message.warning('文件URL不存在，无法下载');
       }
     }
  }
};
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #f8f9fa;
  border-radius: 8px;
  margin: 20px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px; /* 调整按钮之间的间距 */
}

/* 筛选区样式 */
.filter-section {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.filter-row {
  margin-bottom: 15px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.text-right {
  text-align: right;
}

/* 列表视图样式 */
.list-view {
  margin-bottom: 20px;
}

/* 卡片视图样式 */
.card-view {
  margin-bottom: 20px;
}

.file-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  overflow: hidden;
  transition: all 0.3s ease;
  position: relative;
  cursor: pointer;
  border: 2px solid transparent;
}

.file-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
  border-color: #409eff;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
}

.file-card:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.file-thumbnail {
  height: 120px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.file-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.file-icon {
  font-size: 48px;
  color: #909399;
}

.file-info {
  padding: 15px;
}

.file-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.click-hint {
  color: #409eff;
  font-size: 16px;
  opacity: 0.7;
  transition: all 0.3s ease;
  margin-left: 8px;
}

.file-card:hover .click-hint {
  opacity: 1;
  transform: scale(1.1);
}

.file-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.file-time {
  font-size: 12px;
  color: #909399;
}

.file-creator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #606266;
}

.file-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 6px;
  padding: 8px;
  display: flex;
  gap: 6px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

/* 图片预览对话框 */
.image-preview-dialog {
  max-width: 80vw;
}

.image-preview-dialog .el-message-box__content {
  text-align: center;
}

/* Markdown编辑器样式 */
.markdown-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  background: #f5f7fa;
  padding: 10px;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.editor-toolbar .el-button {
  margin: 0;
}

.markdown-textarea {
  border: none;
  border-radius: 0;
}

 .markdown-textarea .el-textarea__inner {
   border: none;
   border-radius: 0;
   font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
   font-size: 14px;
   line-height: 1.6;
   padding: 15px;
 }
 
 /* 文件上传组件样式 */
 .el-upload-dragger {
   border: 2px dashed #d9d9d9;
   border-radius: 6px;
   box-sizing: border-box;
   width: 100%;
   height: 180px;
   text-align: center;
   cursor: pointer;
   position: relative;
   overflow: hidden;
   transition: border-color 0.3s;
 }
 
 .el-upload-dragger:hover {
   border-color: #409eff;
 }
 
 .el-upload-dragger .el-icon-upload {
   font-size: 67px;
   color: #c0c4cc;
   margin: 40px 0 16px;
   line-height: 50px;
 }
 
 .el-upload__text {
   color: #606266;
   font-size: 14px;
   text-align: center;
 }
 
 .el-upload__text em {
   color: #409eff;
   font-style: normal;
 }
 
 .el-upload__tip {
   font-size: 12px;
   color: #606266;
   margin-top: 7px;
 }

.preview-toggle {
  text-align: center;
  padding: 10px;
  background: #f5f7fa;
  border-top: 1px solid #dcdfe6;
}

.markdown-preview {
  border-top: 1px solid #dcdfe6;
  background: #fff;
}

.preview-header {
  background: #f5f7fa;
  padding: 10px 15px;
  border-bottom: 1px solid #dcdfe6;
  font-weight: 500;
  color: #606266;
}

.preview-content {
  padding: 20px;
  line-height: 1.6;
  color: #303133;
}

.preview-content h1,
.preview-content h2,
.preview-content h3 {
  margin: 16px 0 8px 0;
  color: #303133;
}

.preview-content h1 {
  font-size: 24px;
  border-bottom: 2px solid #409eff;
  padding-bottom: 8px;
}

.preview-content h2 {
  font-size: 20px;
  border-bottom: 1px solid #e4e7ed;
  padding-bottom: 6px;
}

.preview-content h3 {
  font-size: 18px;
}

.preview-content p {
  margin: 8px 0;
}

.preview-content ul {
  margin: 8px 0;
  padding-left: 20px;
}

.preview-content li {
  margin: 4px 0;
}

.preview-content code {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  color: #e6a23c;
}

.preview-content pre {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 10px 0;
}

.preview-content pre code {
  background: none;
  padding: 0;
  color: #303133;
}

.preview-content a {
  color: #409eff;
  text-decoration: none;
}

.preview-content a:hover {
  text-decoration: underline;
}

.preview-content img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 10px 0;
}

.preview-content blockquote {
  border-left: 4px solid #409eff;
  margin: 10px 0;
  padding: 10px 15px;
  background: #f8f9fa;
  color: #606266;
}



/* 文件预览样式 */
.desktop-file-preview {
  padding: 20px 0;
}

.desktop-file-preview .preview-header {
  margin-bottom: 20px;
  text-align: center;
}

.desktop-file-preview .preview-header h4 {
  margin: 0 0 10px 0;
  color: #409eff;
  font-size: 18px;
}

.desktop-file-preview .preview-tip {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.file-preview-list {
  margin-bottom: 20px;
}

.file-preview-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 10px;
  background: #fafafa;
}

.file-preview-item:last-child {
  margin-bottom: 0;
}

.file-preview-item .file-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.file-preview-item .file-icon {
  font-size: 24px;
  color: #606266;
}

.file-preview-item .file-details {
  flex: 1;
}

.file-preview-item .file-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.file-preview-item .file-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.file-preview-item .file-size {
  font-size: 12px;
  color: #909399;
}

.file-preview-item .file-actions {
  margin-left: 15px;
}

.preview-footer {
  text-align: center;
  padding: 15px;
  background: #f0f9ff;
  border: 1px solid #b3d8ff;
  border-radius: 6px;
}

 .file-tip {
   margin: 0;
   color: #409eff;
   font-size: 13px;
   display: flex;
   align-items: center;
   justify-content: center;
   gap: 5px;
 }

/* 内容预览对话框样式 */
.content-preview-dialog {
   max-width: 95vw !important;
   max-height: 90vh !important;
   border-radius: 16px !important;
   overflow: hidden !important;
   box-shadow: 0 20px 60px rgba(0,0,0,0.3) !important;
   display: flex !important;
   flex-direction: column !important;
   margin: 0 auto !important;
   position: relative !important;
   top: 50% !important;
   transform: translateY(-50%) !important;
 }

.content-preview-dialog .el-message-box__content {
   max-height: 70vh !important;
   overflow-y: auto !important;
   padding: 40px !important;
   line-height: 1.8 !important;
   word-wrap: break-word !important;
   overflow-wrap: break-word !important;
   background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%) !important;
   font-family: 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif !important;
   position: relative !important;
   text-align: left !important;
   display: block !important;
 }

/* 确保内容不会被截断 */
.content-preview-dialog .el-message-box__content > * {
   max-width: calc(100% - 20px) !important;
   box-sizing: border-box !important;
   margin-right: 10px !important;
   text-align: left !important;
 }

/* 确保滚动条有足够空间 */
.content-preview-dialog .el-message-box__content {
   padding-right: 50px !important;
   text-align: left !important;
   display: block !important;
 }

/* 滚动条样式优化 */
.content-preview-dialog .el-message-box__content::-webkit-scrollbar {
   width: 16px !important;
 }

.content-preview-dialog .el-message-box__content::-webkit-scrollbar-track {
   background: rgba(241, 241, 241, 0.9) !important;
   border-radius: 8px !important;
   margin: 4px !important;
   border: 1px solid rgba(0,0,0,0.1) !important;
 }

.content-preview-dialog .el-message-box__content::-webkit-scrollbar-thumb {
   background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
   border-radius: 8px !important;
   border: 2px solid rgba(255, 255, 255, 0.9) !important;
   min-height: 40px !important;
 }

.content-preview-dialog .el-message-box__content::-webkit-scrollbar-thumb:hover {
   background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%) !important;
   transform: scale(1.05) !important;
   box-shadow: 0 2px 8px rgba(0,0,0,0.3) !important;
 }

.content-preview-dialog .el-message-box__header {
   background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
   border-bottom: none;
   padding: 25px 40px;
   border-radius: 16px 16px 0 0;
   position: relative;
   overflow: hidden;
 }

.content-preview-dialog .el-message-box__header::before {
   content: '';
   position: absolute;
   top: 0;
   left: 0;
   right: 0;
   bottom: 0;
   background: linear-gradient(45deg, transparent 30%, rgba(255,255,255,0.1) 50%, transparent 70%);
   animation: shimmer 3s infinite;
 }

@keyframes shimmer {
   0% { transform: translateX(-100%); }
   100% { transform: translateX(100%); }
 }

.content-preview-dialog .el-message-box__title {
   font-size: 22px;
   font-weight: 700;
   color: #ffffff;
   text-shadow: 0 2px 4px rgba(0,0,0,0.3);
   position: relative;
   z-index: 1;
 }

.content-preview-dialog .el-message-box__close {
   color: #ffffff;
   font-size: 22px;
   transition: all 0.3s ease;
   position: relative;
   z-index: 1;
 }

.content-preview-dialog .el-message-box__close:hover {
   color: #f0f0f0;
   transform: scale(1.2) rotate(90deg);
   background: rgba(255,255,255,0.2);
   border-radius: 50%;
   padding: 4px;
 }

/* Markdown预览样式 */
.markdown-paragraph {
   margin: 20px 0 !important;
   line-height: 1.9 !important;
   color: #2c3e50 !important;
   font-size: 17px !important;
   text-align: justify !important;
   text-indent: 0 !important;
   letter-spacing: 0.3px !important;
   font-weight: 400 !important;
   transition: all 0.3s ease !important;
 }

.markdown-paragraph:first-child {
   margin-top: 0;
 }

.markdown-paragraph:last-child {
   margin-bottom: 0;
 }

.markdown-paragraph:hover {
   color: #1a252f;
   transform: translateX(5px);
   padding-left: 10px;
   border-left: 3px solid #667eea;
   background: linear-gradient(90deg, rgba(102, 126, 234, 0.05), transparent);
   border-radius: 0 8px 8px 0;
 }

/* 标题样式优化 */
.content-preview-dialog h1,
.content-preview-dialog h2,
.content-preview-dialog h3,
.content-preview-dialog h4,
.content-preview-dialog h5,
.content-preview-dialog h6 {
   margin: 32px 0 20px 0;
   color: #1a252f;
   font-weight: 700;
   line-height: 1.2;
   position: relative;
   transition: all 0.3s ease;
 }

.content-preview-dialog h1 {
   font-size: 36px !important;
   background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
   -webkit-background-clip: text !important;
   -webkit-text-fill-color: transparent !important;
   background-clip: text !important;
   padding-bottom: 16px !important;
   margin-top: 0 !important;
   text-align: center !important;
   border-bottom: 4px solid transparent !important;
   border-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
   border-image-slice: 1 !important;
 }

.content-preview-dialog h2 {
   font-size: 30px;
   color: #667eea;
   border-bottom: 3px solid #667eea;
   padding-bottom: 12px;
   position: relative;
 }

.content-preview-dialog h2::after {
   content: '';
   position: absolute;
   bottom: -3px;
   left: 0;
   width: 60px;
   height: 3px;
   background: linear-gradient(90deg, #667eea, transparent);
 }

.content-preview-dialog h3 {
   font-size: 26px;
   color: #764ba2;
   border-left: 4px solid #764ba2;
   padding-left: 16px;
   margin-left: -20px;
 }

.content-preview-dialog h4 {
   font-size: 22px;
   color: #5a6c7d;
   background: linear-gradient(90deg, rgba(102, 126, 234, 0.1), transparent);
   padding: 8px 16px;
   border-radius: 0 20px 20px 0;
   margin-left: -20px;
 }

.content-preview-dialog h5 {
   font-size: 20px;
   color: #7f8c8d;
   font-style: italic;
 }

.content-preview-dialog h6 {
   font-size: 18px;
   color: #95a5a6;
   text-transform: uppercase;
   letter-spacing: 1px;
 }

.content-preview-dialog h1:hover,
.content-preview-dialog h2:hover,
.content-preview-dialog h3:hover,
.content-preview-dialog h4:hover,
.content-preview-dialog h5:hover,
.content-preview-dialog h6:hover {
   transform: translateX(10px);
   transition: all 0.3s ease;
 }

.markdown-list {
   margin: 24px 0;
   padding-left: 32px;
   list-style: none;
   position: relative;
 }

.markdown-list::before {
   content: '';
   position: absolute;
   left: 16px;
   top: 0;
   bottom: 0;
   width: 2px;
   background: linear-gradient(180deg, #667eea, #764ba2, transparent);
   border-radius: 1px;
 }

.markdown-list-item {
   margin: 16px 0;
   line-height: 1.7;
   position: relative;
   padding: 12px 16px;
   background: rgba(102, 126, 234, 0.03);
   border-radius: 8px;
   transition: all 0.3s ease;
   border-left: 3px solid transparent;
 }

.markdown-list-item::before {
   content: '✦';
   color: #667eea;
   font-weight: bold;
   position: absolute;
   left: -24px;
   font-size: 16px;
   background: #ffffff;
   border-radius: 50%;
   width: 24px;
   height: 24px;
   display: flex;
   align-items: center;
   justify-content: center;
   box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
 }

.markdown-list-item:hover {
   background: rgba(102, 126, 234, 0.08);
   border-left-color: #667eea;
   transform: translateX(8px);
   box-shadow: 0 4px 16px rgba(102, 126, 234, 0.15);
 }

/* 有序列表样式 */
.content-preview-dialog ol {
   margin: 24px 0;
   padding-left: 32px;
   counter-reset: item;
   position: relative;
 }

.content-preview-dialog ol::before {
   content: '';
   position: absolute;
   left: 16px;
   top: 0;
   bottom: 0;
   width: 2px;
   background: linear-gradient(180deg, #764ba2, #667eea, transparent);
   border-radius: 1px;
 }

.content-preview-dialog ol li {
   margin: 16px 0;
   line-height: 1.7;
   counter-increment: item;
   position: relative;
   padding: 12px 16px;
   background: rgba(118, 75, 162, 0.03);
   border-radius: 8px;
   transition: all 0.3s ease;
   border-left: 3px solid transparent;
 }

.content-preview-dialog ol li::before {
   content: counter(item);
   color: #ffffff;
   font-weight: bold;
   position: absolute;
   left: -28px;
   font-size: 14px;
   background: linear-gradient(135deg, #764ba2, #667eea);
   border-radius: 50%;
   width: 28px;
   height: 28px;
   display: flex;
   align-items: center;
   justify-content: center;
   box-shadow: 0 2px 8px rgba(118, 75, 162, 0.3);
 }

.content-preview-dialog ol li:hover {
   background: rgba(118, 75, 162, 0.08);
   border-left-color: #764ba2;
   transform: translateX(8px);
   box-shadow: 0 4px 16px rgba(118, 75, 162, 0.15);
 }

.code-block {
   background: linear-gradient(135deg, #1e1e1e 0%, #2d2d2d 100%) !important;
   border: 2px solid #3a3a3a !important;
   border-radius: 12px !important;
   padding: 24px !important;
   margin: 24px 0 !important;
   overflow-x: auto !important;
   font-family: 'Fira Code', 'Monaco', 'Menlo', 'Ubuntu Mono', 'Consolas', monospace !important;
   font-size: 15px !important;
   line-height: 1.7 !important;
   box-shadow: 0 8px 32px rgba(0,0,0,0.3) !important;
   position: relative !important;
   color: #f8f8f2 !important;
   transition: all 0.3s ease !important;
 }

.code-block::before {
   content: '💻';
   position: absolute;
   top: 12px;
   right: 16px;
   font-size: 18px;
   opacity: 0.8;
   filter: drop-shadow(0 2px 4px rgba(0,0,0,0.3));
 }

.code-block::after {
   content: '';
   position: absolute;
   top: 0;
   left: 0;
   right: 0;
   height: 4px;
   background: linear-gradient(90deg, #667eea, #764ba2, #667eea);
   border-radius: 12px 12px 0 0;
 }

.code-block:hover {
   transform: translateY(-4px);
   box-shadow: 0 12px 40px rgba(0,0,0,0.4);
   border-color: #667eea;
 }

.code-block code {
   background: none;
   padding: 0;
   color: #f8f8f2;
   font-size: inherit;
   font-weight: 500;
   text-shadow: 0 1px 2px rgba(0,0,0,0.5);
 }

.inline-code {
   background: linear-gradient(135deg, #f1f3f4 0%, #e8eaed 100%);
   color: #d73a49;
   padding: 4px 8px;
   border-radius: 4px;
   font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', 'Consolas', monospace;
   font-size: 0.9em;
   font-weight: 500;
   border: 1px solid #dadce0;
 }

.markdown-link {
   color: #667eea;
   text-decoration: none;
   border-bottom: 2px solid transparent;
   transition: all 0.3s ease;
   font-weight: 500;
   padding: 2px 4px;
   border-radius: 4px;
 }

.markdown-link:hover {
   border-bottom-color: #667eea;
   background: rgba(102, 126, 234, 0.1);
   text-decoration: none;
   transform: translateY(-1px);
 }

.markdown-image {
   border-radius: 12px;
   box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
   margin: 24px 0;
   transition: all 0.3s ease;
   border: 3px solid #ffffff;
 }

.markdown-image:hover {
   transform: scale(1.02);
   box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
 }

.markdown-quote {
   border-left: 6px solid #667eea;
   margin: 28px 0;
   padding: 24px 28px;
   color: #4a5568;
   font-style: italic;
   background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
   border-radius: 0 16px 16px 0;
   position: relative;
   box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
   transition: all 0.3s ease;
   border: 1px solid rgba(102, 126, 234, 0.1);
 }

.markdown-quote::before {
   content: '"';
   font-size: 64px;
   color: #667eea;
   position: absolute;
   top: 8px;
   left: 20px;
   opacity: 0.2;
   font-family: serif;
   text-shadow: 0 2px 4px rgba(0,0,0,0.1);
 }

.markdown-quote::after {
   content: '"';
   font-size: 64px;
   color: #764ba2;
   position: absolute;
   bottom: -16px;
   right: 20px;
   opacity: 0.2;
   font-family: serif;
   text-shadow: 0 2px 4px rgba(0,0,0,0.1);
 }

.markdown-quote:hover {
   transform: translateX(8px);
   box-shadow: 0 8px 32px rgba(102, 126, 234, 0.2);
   border-color: rgba(102, 126, 234, 0.3);
   background: linear-gradient(135deg, #f0f4ff 0%, #ffffff 100%);
 }

.markdown-hr {
   border: none;
   height: 4px;
   background: linear-gradient(90deg, transparent, #667eea, #764ba2, #667eea, transparent);
   margin: 40px 0;
   border-radius: 2px;
   position: relative;
   overflow: hidden;
 }

.markdown-hr::before {
   content: '';
   position: absolute;
   top: 0;
   left: -100%;
   width: 100%;
   height: 100%;
   background: linear-gradient(90deg, transparent, rgba(255,255,255,0.6), transparent);
   animation: hrShine 4s infinite;
 }

@keyframes hrShine {
   0% { left: -100%; }
   100% { left: 100%; }
 }

/* 图片预览对话框样式 */
.image-preview-dialog {
   max-width: 80vw;
 }

.image-preview-dialog .el-message-box__content {
   text-align: center;
   padding: 20px;
 }

 .image-preview-dialog img {
   max-width: 100%;
   height: auto;
   border-radius: 8px;
   box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
 }

/* 无内容提示样式 */
.no-content {
   text-align: center;
   padding: 60px 30px;
   color: #7f8c8d;
   font-size: 18px;
   background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
   border-radius: 16px;
   border: 3px dashed #bdc3c7;
   box-shadow: 0 4px 16px rgba(0,0,0,0.05);
   position: relative;
   overflow: hidden;
 }

.no-content::before {
   content: '📄';
   display: block;
   font-size: 64px;
   margin-bottom: 20px;
   animation: bounce 2s infinite;
 }

.no-content::after {
   content: '';
   position: absolute;
   top: 0;
   left: -100%;
   width: 100%;
   height: 100%;
   background: linear-gradient(90deg, transparent, rgba(255,255,255,0.4), transparent);
   animation: shine 3s infinite;
 }

@keyframes bounce {
   0%, 20%, 50%, 80%, 100% {
     transform: translateY(0);
   }
   40% {
     transform: translateY(-10px);
   }
   60% {
     transform: translateY(-5px);
   }
 }

@keyframes shine {
   0% {
     left: -100%;
   }
   100% {
     left: 100%;
   }
 }

.file-replace-section {
   display: flex;
   align-items: center;
   justify-content: space-between;
   padding: 15px;
   background: #f8f9fa;
   border: 1px solid #e9ecef;
   border-radius: 8px;
   margin-bottom: 10px;
}

.current-file-info {
   display: flex;
   align-items: center;
   gap: 8px;
   flex: 1;
}

.current-file-info i {
   font-size: 20px;
   color: #409eff;
}

.current-file-name {
   font-weight: 500;
   color: #303133;
   margin-right: 10px;
}

.file-replace-actions {
   display: flex;
   gap: 10px;
}

.file-replace-dialog {
   padding: 20px 0;
}

.replace-tip {
   color: #e6a23c;
   background: #fdf6ec;
   padding: 10px;
   border-radius: 4px;
   border-left: 4px solid #e6a23c;
   margin-bottom: 20px;
   font-size: 14px;
}

.file-replace-dialog .el-upload-dragger {
   height: 150px;
}

.file-replace-dialog .el-upload__text {
   margin-top: 20px;
}
</style>