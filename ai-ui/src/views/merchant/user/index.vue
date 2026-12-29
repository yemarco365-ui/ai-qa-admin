<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <el-form-item label="账号" prop="userAccount">
        <el-input
          v-model="queryParams.userAccount"
          placeholder="请输入账号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="用户昵称" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入用户昵称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="用户角色" prop="userRole" label-width="140px">
        <el-select 
          v-model="queryParams.userRole" 
          placeholder="请选择用户角色" 
          clearable
          style="width: 200px;"
        >
          <el-option
            v-for="dict in dict.type.user_role"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['merchant:user:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['merchant:user:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['merchant:user:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['merchant:user:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="id" align="center" prop="id" width="80" />
      <el-table-column label="账号" align="center" prop="userAccount" width="120" />
      <el-table-column label="用户昵称" align="center" prop="userName" width="120" />
      <el-table-column label="用户头像" align="center" prop="userAvatar" width="100">
        <template slot-scope="scope">
          <el-image 
            v-if="scope.row.userAvatar" 
            :src="getImageUrl(scope.row.userAvatar)" 
            style="width: 40px; height: 40px; border-radius: 50%;"
            fit="cover"
            :preview-src-list="[getImageUrl(scope.row.userAvatar)]"
            @error="handleImageError"
          />
          <span v-else>无头像</span>
        </template>
      </el-table-column>
      <el-table-column label="用户角色：user/admin" align="center" prop="userRole" width="150">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.user_role" :value="scope.row.userRole"/>
        </template>
      </el-table-column>
      <el-table-column label="用户简介" align="center" prop="userProfile" width="200">
        <template slot-scope="scope">
          <el-tooltip v-if="scope.row.userProfile" :content="scope.row.userProfile" placement="top">
            <span>{{ scope.row.userProfile.length > 20 ? scope.row.userProfile.substring(0, 20) + '...' : scope.row.userProfile }}</span>
          </el-tooltip>
          <span v-else>无简介</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['merchant:user:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['merchant:user:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改人员管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="账号" prop="userAccount">
          <el-input v-model="form.userAccount" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" prop="userPassword" required>
          <el-input v-model="form.userPassword" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword" v-if="!form.id" required>
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>
        <el-form-item label="用户昵称" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入用户昵称" />
        </el-form-item>
        <el-form-item label="用户头像" prop="userAvatar">
          <image-upload v-model="form.userAvatar"/>
        </el-form-item>
        <el-form-item label="用户简介" prop="userProfile">
          <el-input v-model="form.userProfile" type="textarea" :rows="3" placeholder="请输入用户简介" />
        </el-form-item>
        <el-form-item label="用户角色：user/admin" prop="userRole">
          <el-select 
            v-model="form.userRole" 
            placeholder="请选择用户角色：user/admin"
            style="width: 100%;"
          >
            <el-option
              v-for="dict in dict.type.user_role"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listUser, getUser, delUser, addUser, updateUser } from "@/api/merchant/user"
import ImageUpload from "@/components/ImageUpload"

export default {
  name: "User",
  dicts: ['user_role'],
  components: { ImageUpload },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 子表选中数据
      checkedUser: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 人员管理表格数据
      userList: [],
      // 人员管理表格数据
      userList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userAccount: null,
        userName: null,
        userRole: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        userAccount: [
          { required: true, message: "账号不能为空", trigger: "blur" }
        ],
                 userPassword: [
           { 
             required: false, 
             message: "密码不能为空", 
             trigger: "blur",
             validator: this.validatePassword
           }
         ],
        confirmPassword: [
          { required: false, message: "确认密码不能为空", trigger: "blur" },
          { validator: this.validateConfirmPassword, trigger: "blur" }
        ],
        userName: [
          { required: true, message: "用户昵称不能为空", trigger: "blur" }
        ],
        userRole: [
          { required: true, message: "用户角色：user/admin不能为空", trigger: "change" }
        ],
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
         // 验证密码
     validatePassword(rule, value, callback) {
       // 新增时密码必填
       if (!this.form.id && !value) {
         callback(new Error('新增用户时密码不能为空'));
       } else {
         callback();
       }
     },
     // 验证确认密码
     validateConfirmPassword(rule, value, callback) {
       if (this.form.userPassword && value !== this.form.userPassword) {
         callback(new Error('两次输入密码不一致!'));
       } else {
         callback();
       }
     },
    /** 查询人员管理列表 */
    getList() {
      this.loading = true
      listUser(this.queryParams).then(response => {
        this.userList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
         // 表单重置
     reset() {
       this.form = {
         id: null,
         userAccount: null,
         userPassword: null,
         confirmPassword: null,
         userName: null,
         userAvatar: null,
         userProfile: null,
         userRole: null,
         editTime: null,
         createTime: null,
         updateTime: null,
         isDelete: null
       }
       this.resetForm("form")
     },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加人员管理"
    },
         /** 修改按钮操作 */
     handleUpdate(row) {
       this.reset()
       const id = row.id || this.ids
       getUser(id).then(response => {
         this.form = response.data
         // 编辑时不显示确认密码字段，清空确认密码
         this.form.confirmPassword = null
         this.open = true
         this.title = "修改人员管理"
       })
     },
    /** 提交按钮 */
    submitForm() {
      // 新增时验证密码必填和一致性
      if (!this.form.id) {
        if (!this.form.userPassword) {
          this.$modal.msgError("新增用户时密码不能为空");
          return;
        }
        if (!this.form.confirmPassword) {
          this.$modal.msgError("请确认密码");
          return;
        }
        if (this.form.userPassword !== this.form.confirmPassword) {
          this.$modal.msgError("两次输入密码不一致");
          return;
        }
      }
      
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateUser(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addUser(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除人员管理编号为"' + ids + '"的数据项？').then(function() {
        return delUser(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
	/** 人员管理序号 */
    rowUserIndex({ row, rowIndex }) {
      row.index = rowIndex + 1
    },
    /** 人员管理添加按钮操作 */
    handleAddUser() {
      let obj = {}
      obj.userName = ""
      obj.userAvatar = ""
      obj.userRole = ""
      obj.createTime = ""
      this.userList.push(obj)
    },
    /** 人员管理删除按钮操作 */
    handleDeleteUser() {
      if (this.checkedUser.length == 0) {
        this.$modal.msgError("请先选择要删除的人员管理数据")
      } else {
        const userList = this.userList
        const checkedUser = this.checkedUser
        this.userList = userList.filter(function(item) {
          return checkedUser.indexOf(item.index) == -1
        })
      }
    },
    /** 复选框选中数据 */
    handleUserSelectionChange(selection) {
      this.checkedUser = selection.map(item => item.index)
    },
         /** 导出按钮操作 */
     handleExport() {
       this.download('merchant/user/export', {
         ...this.queryParams
       }, `user_${new Date().getTime()}.xlsx`)
     },
     /** 处理图片URL */
     getImageUrl(avatar) {
       if (!avatar) return ''
       
       // 如果是完整的URL，直接返回
       if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
         return avatar
       }
       
       // 如果是以/开头的绝对路径，拼接基础URL
       if (avatar.startsWith('/')) {
         const baseUrl = process.env.VUE_APP_BASE_API || '/dev-api'
         return baseUrl + avatar
       }
       
       // 如果是相对路径，拼接基础URL
       const baseUrl = process.env.VUE_APP_BASE_API || '/dev-api'
       return baseUrl + '/' + avatar
     },
     /** 处理图片加载错误 */
     handleImageError() {
       console.warn('图片加载失败，可能是路径不正确或文件不存在')
       console.log('当前图片路径:', this.form.userAvatar)
     }
  }
}
</script>