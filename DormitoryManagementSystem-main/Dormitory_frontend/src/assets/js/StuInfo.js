import request from "@/utils/request";

const {ElMessage} = require("element-plus");

export default {
    name: "StuInfo",
    data() {
        // 手机号验证
        const checkPhone = (rule, value, callback) => {
            const phoneReg = /^1[3|4|5|6|7|8][0-9]{9}$/;
            if (!value) {
                return callback(new Error("电话号码不能为空"));
            }
            setTimeout(() => {
                if (!Number.isInteger(+value)) {
                    callback(new Error("请输入数字值"));
                } else {
                    if (phoneReg.test(value)) {
                        callback();
                    } else {
                        callback(new Error("电话号码格式不正确"));
                    }
                }
            }, 100);
        };
        const checkPass = (rule, value, callback) => {
            if (!this.editJudge) {
                if (value == "") {
                    callback(new Error("请再次输入密码"));
                } else if (value !== this.form.password) {
                    callback(new Error("两次输入密码不一致!"));
                } else {
                    callback();
                }
            } else {
                callback();
            }
        };
        return {
            showpassword: true,
            judgeAddOrEdit: true,
            loading: true,
            editJudge: true,
            disabled: false,
            judge: false,
            dialogVisible: false,
            search: "",
            currentPage: 1,
            pageSize: 10,
            total: 0,
            tableData: [],
            form: {
                username: "",
                name: "",
                age: "",
                gender: "",
                phoneNum: "",
                email: "",
                college: "",
                admissionYear: null,
            },
            // 当前登录用户身份
            isAdmin: false,
            rules: {
                username: [
                    {required: true, message: "请输入学号", trigger: "blur"},
                    {
                        pattern: /^\d{12}$/, 
                        message: "必须是12位数字",
                        trigger: "blur",
                    },
                ],
                name: [
                    {required: true, message: "请输入姓名", trigger: "blur"},
                    {
                        pattern: /^(?:[\u4E00-\u9FA5·]{2,10})$/,
                        message: "必须由 2 到 10 个汉字组成",
                        trigger: "blur",
                    },
                ],
                age: [
                    {required: true, message: "请输入年龄", trigger: "blur"},
                    {type: "number", message: "年龄必须为数字值", trigger: "blur"},
                    {
                        pattern: /^(1|[1-9]\d?|100)$/,
                        message: "范围：1-100",
                        trigger: "blur",
                    },
                ],
                gender: [{required: true, message: "请选择性别", trigger: "change"}],
                phoneNum: [{required: true, validator: checkPhone, trigger: "blur"}],
                password: [
                    {required: true, message: "请输入密码", trigger: "blur"},
                    {
                        min: 6,
                        max: 20,
                        message: "长度在 6 到 20 个字符",
                        trigger: "blur",
                    },
                ],
                checkPass: [{validator: checkPass, trigger: "blur"}],
                admissionYear: [
                    { 
                        validator: (rule, value, callback) => {
                            if (value === null || value === undefined || value === '') {
                                callback();
                                return;
                            }
                            if (!Number.isInteger(value)) {
                                callback(new Error("入学年份必须为数字"));
                            } else if (value < 1900 || value > new Date().getFullYear() + 1) {
                                callback(new Error("入学年份必须在合理范围内"));
                            } else {
                                callback();
                            }
                        },
                        trigger: "blur"
                    }
                ],
            },
            editDisplay: {
                display: "block",
            },
            display: {
                display: "none",
            },
            // 批量导入相关
            importDialogVisible: false,
            fileList: [],
            importLoading: false,
            // 批量删除相关
            multipleSelection: [],
            // 排序相关
            sortField: null,
            sortOrder: null,
        };
    },
    created() {
        this.load();
        this.loading = true;
        // 检查当前用户身份
        this.checkUserIdentity();
        setTimeout(() => {
            //设置延迟执行
            this.loading = false;
        }, 1000);
    },
    methods: {
        // 表格排序事件处理
        handleSortChange({ column, prop, order }) {
            if (prop && order) {
                this.sortField = prop;
                // Element Plus中 order 为 'ascending' 或 'descending'
                this.sortOrder = order === 'ascending' ? 'asc' : 'desc';
            } else {
                // 如果没有排序，则重置为默认排序
                this.sortField = null;
                this.sortOrder = null;
            }
            // 重新加载数据
            this.currentPage = 1; // 排序时回到第一页
            this.load();
        },
        
        // 检查当前用户身份
        checkUserIdentity() {
            const identity = sessionStorage.getItem("identity");
            // 解析JSON字符串并检查是否为admin
            try {
                const parsedIdentity = JSON.parse(identity);
                this.isAdmin = parsedIdentity === 'admin';
            } catch (e) {
                // 如果解析失败，直接比较字符串
                this.isAdmin = identity === '"admin"' || identity === 'admin';
            }
        },
        async load() {
            request.get("/stu/find", {
                params: {
                    pageNum: this.currentPage,
                    pageSize: this.pageSize,
                    search: this.search,
                    sortField: this.sortField,  // 添加排序字段
                    sortOrder: this.sortOrder   // 添加排序顺序
                },
            }).then((res) => {
                console.log(res);
                this.tableData = res.data.records;
                this.total = res.data.total;
                this.loading = false;
            });
        },
        reset() {
            this.search = ''
            request.get("/stu/find", {
                params: {
                    pageNum: 1,
                    pageSize: this.pageSize,
                    search: this.search,
                },
            }).then((res) => {
                console.log(res);
                this.tableData = res.data.records;
                this.total = res.data.total;
                this.loading = false;
            });
        },
        filterTag(value, row) {
            return row.gender === value;
        },
        add() {
            this.dialogVisible = true;
            this.$nextTick(() => {
                this.$refs.form.resetFields();
                this.judgeAddOrEdit = false;
                this.editDisplay = {display: "none"};
                this.disabled = false;
                this.form = {};
                this.judge = false;
            });
        },
        save() {
            this.$refs.form.validate((valid) => {
                if (valid) {
                    if (this.judge === false) {
                        //新增
                        request.post("/stu/add", this.form).then((res) => {
                            console.log(res);
                            if (res.code === "0") {
                                ElMessage({
                                    message: "新增成功",
                                    type: "success",
                                });
                                this.search = "";
                                this.loading = true;
                                this.load();
                                this.dialogVisible = false;
                            } else {
                                ElMessage({
                                    message: res.msg,
                                    type: "error",
                                });
                            }
                        });
                    } else {
                        //修改
                        // 只有管理员可以修改入学年份字段
                        const updateData = {...this.form};
                        if (!this.isAdmin) {
                            // 如果不是管理员，移除admissionYear字段，不更新入学年份
                            delete updateData.admissionYear;
                        }
                        // 如果是管理员，保留所有字段，包括入学年份
                        
                        request.put("/stu/update", updateData).then((res) => {
                            console.log(res);
                            if (res.code === "0") {
                                ElMessage({
                                    message: "修改成功",
                                    type: "success",
                                });
                                this.search = "";
                                this.load();
                                this.dialogVisible = false;
                            } else {
                                ElMessage({
                                    message: res.msg,
                                    type: "error",
                                });
                            }
                        });
                    }
                }
            });
        },
        cancel() {
            this.$refs.form.resetFields();
            this.display = {display: "none"};
            this.editJudge = true;
            this.disabled = true;
            this.showpassword = true;
            this.dialogVisible = false;
        },
        EditPass() {
            if (this.editJudge) {
                this.showpassword = false;
                this.display = {display: "flex"};
                this.disabled = false;
                this.editJudge = false;
            } else {
                this.showpassword = true;
                this.display = {display: "none"};
                this.editJudge = true;
                this.disabled = true;
            }
        },
        handleEdit(row) {
            //修改
            //判断操作类型
            this.judge = true;
            // 生拷贝
            this.dialogVisible = true;
            this.$nextTick(() => {
                this.$refs.form.resetFields();
                this.form = JSON.parse(JSON.stringify(row));
                this.judgeAddOrEdit = true;
                this.editDisplay = {display: "block"};
                this.disabled = true;
            });
        },
        async handleDelete(username) {
            //删除
            console.log(username);
            request.delete("/stu/delete/" + username).then((res) => {
                if (res.code === "0") {
                    ElMessage({
                        message: "删除成功",
                        type: "success",
                    });
                    this.search = "";
                    this.load();
                } else {
                    ElMessage({
                        message: res.msg,
                        type: "error",
                    });
                }
            });
        },
        handleSizeChange(pageSize) {
            //改变每页个数
            this.pageSize = pageSize;
            this.load();
        },
        handleCurrentChange(pageNum) {
            //改变页码
            this.currentPage = pageNum;
            this.load();
        },
        
        // 处理表格多选
        handleSelectionChange(val) {
            this.multipleSelection = val;
        },
        
        // 批量删除
        batchDelete() {
            if (this.multipleSelection.length === 0) {
                ElMessage({
                    message: "请先选择要删除的学生",
                    type: "warning",
                });
                return;
            }
            
            const usernames = this.multipleSelection.map(item => item.username);
            
            this.$confirm(
                `确定要删除选中的 ${this.multipleSelection.length} 名学生吗？`,
                '批量删除确认',
                {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning',
                }
            ).then(() => {
                request.delete('/stu/batchDelete', { data: usernames }).then((res) => {
                    if (res.code === "0") {
                        ElMessage({
                            message: `成功删除 ${res.data} 名学生`,
                            type: "success",
                        });
                        this.load(); // 重新加载数据
                        this.multipleSelection = []; // 清空选中项
                    } else {
                        ElMessage({
                            message: res.msg || "批量删除失败",
                            type: "error",
                        });
                    }
                }).catch(error => {
                    ElMessage({
                        message: error.response?.data?.msg || "批量删除失败：" + error.message,
                        type: "error",
                    });
                });
            }).catch(() => {
                // 用户取消删除
            });
        },
    },
};