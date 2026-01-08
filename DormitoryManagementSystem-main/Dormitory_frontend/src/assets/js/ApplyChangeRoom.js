import request from "@/utils/request";
import { ElMessage } from 'element-plus';
export default {
    name: "AdjustRoomInfo",
    data() {
        const checkRoomState = (rule, value, callback) => {
            // 如果值为空，暂时通过验证，等待用户选择
            if (!value) {
                callback();
                return;
            }
            // 尝试将值转换为数字
            const numValue = Number(value);
            this.dormRoomId = numValue;
            if (!isNaN(numValue)) {
                request.get("/room/checkRoomState/" + numValue).then((res) => {
                    request.get("/room/checkRoomExist/" + numValue).then((result) => {
                        if (result.code === "-1") {
                            callback(new Error(result.msg));
                        } else if (res.code === "-1") {
                            callback(new Error(res.msg));
                        } else {
                            callback();
                        }
                    }).catch(() => {
                        callback(new Error("验证房间失败"));
                    });
                }).catch(() => {
                    callback(new Error("验证房间失败"));
                });
            } else {
                callback(new Error("请输入正确的数据"));
            }
        };
        const checkBedState = (rule, value, callback) => {
            // 如果房间号或床位号为空，暂时通过验证，等待用户选择
            if (!this.dormRoomId || !value) {
                callback();
                return;
            }
            // 尝试将值转换为数字
            const numValue = Number(value);
            if (!isNaN(numValue)) {
                request.get("/room/checkBedState/" + this.dormRoomId + '/' + numValue).then((res) => {
                    if (res.code === "0") {
                        callback();
                    } else {
                        callback(new Error(res.msg));
                    }
                }).catch(() => {
                    callback(new Error("验证床位失败"));
                });
            } else {
                callback(new Error("请输入正确的床位号"));
            }
        };
        return {
            loading: true,
            dialogVisible: false,
            detailDialog: false,
            roomSelectDialogVisible: false,
            bedSelectDialogVisible: false,
            search: "",
            currentPage: 1,
            pageSize: 10,
            total: 0,
            tableData: [],
            form: {},
            dormRoomId: 0,
            orderState: false,
            judgeOption: false,
            // 新添加的数据属性
            availableRooms: [],
            roomPageNum: 1,
            roomPageSize: 10,
            roomTotal: 0,
            selectedRoom: null,
            selectedBed: null,
            // 床位锁定状态
            bedLockStatus: {
                1: false,
                2: false,
                3: false,
                4: false
            },
            // 当前登录用户信息
            currentUser: JSON.parse(sessionStorage.getItem("user")) || {},
            hasPendingApplication: false,  // 添加是否有未处理申请的状态
            rules: {
                username: [
                    {required: true, message: "请输入学号", trigger: "blur"},
                    {pattern: /^\d{12}$/, message: "学号必须是12位数字", trigger: "blur",},
                ],
                name: [
                    {required: true, message: "请输入姓名", trigger: "blur"},
                    {pattern: /^(?:[\u4E00-\u9FA5·]{2,10})$/, message: "必须由 2 到 10 个汉字组成", trigger: "blur",},
                ],
                currentRoomId: [
                    {required: true, message: "请输入当前房间号", trigger: "blur"},
                ],
                currentBedId: [
                    {required: true, message: "请输入当前床位号", trigger: "blur"},
                ],
                towardsRoomId: [
                    {validator: checkRoomState, trigger: "blur"},
                ],
                towardsBedId: [
                    {validator: checkBedState, trigger: "blur"},
                ],
            },
        }
    },
    created() {
        this.load();
        this.checkPendingApplication();  // 检查是否有未处理的申请
        this.loading = true;
        setTimeout(() => {
            //设置延迟执行
            this.loading = false;
        }, 1000);
    },
    methods: {
        async load() {
            // 获取当前登录用户信息，只查询当前用户的数据
            const currentUser = JSON.parse(sessionStorage.getItem("user"));
            request.get("/adjustRoom/find", {
                params: {
                    pageNum: this.currentPage,
                    pageSize: this.pageSize,
                    search: this.search,
                    username: currentUser.username // 添加用户名参数以过滤数据
                },
            }).then((res) => {
                this.tableData = res.data.records;
                this.total = res.data.total;
                this.loading = false;
            });
        },
        // 打开选择宿舍对话框
        openRoomSelectDialog() {
            this.roomSelectDialogVisible = true;
            this.loadAvailableRooms();
        },
        // 加载有空床位的宿舍列表
        async loadAvailableRooms() {
            // 首先获取当前学生信息
            const currentUser = JSON.parse(sessionStorage.getItem("user"));
            
            // 获取按学生性别筛选的可用房间
            request.get("/room/availableRoomsWithGender", {
                params: {
                    pageNum: this.roomPageNum,
                    pageSize: this.roomPageSize,
                    studentUsername: currentUser.username
                },
            }).then(async (res) => {
                // 过滤出房间中有真正可用的床位（排除被锁定的床位）
                const roomsWithTrulyAvailableBeds = [];
                for (const room of res.data.records) {
                    // 检查房间中的每个床位
                    for (let bedNum = 1; bedNum <= 4; bedNum++) {
                        const isTrulyAvailable = await this.checkBedTrulyAvailable(room.dormRoomId, bedNum);
                        if (isTrulyAvailable) {
                            // 如果房间中有至少一个真正可用的床位，就包含这个房间
                            roomsWithTrulyAvailableBeds.push(room);
                            break; // 找到一个可用床位就够了，跳出内层循环
                        }
                    }
                }
                
                this.availableRooms = roomsWithTrulyAvailableBeds;
                this.roomTotal = this.availableRooms.length; // 只显示过滤后的数量
            }).catch((error) => {
                ElMessage({
                    message: "获取性别匹配的宿舍信息失败: " + error.message,
                    type: "error",
                });
                this.availableRooms = [];
                this.roomTotal = 0;
            });
        },
        // 点击宿舍行时的处理
        handleRoomClick(row) {
            this.selectedRoom = row;
            // 更新床位锁定状态
            this.updateBedLockStatus();
            this.roomSelectDialogVisible = false;
            this.bedSelectDialogVisible = true;
            this.selectedBed = null;
        },
        
        // 更新床位锁定状态
        async updateBedLockStatus() {
            if (!this.selectedRoom) return;
            
            // 检查每个床位的锁定状态
            for (let bedNum = 1; bedNum <= 4; bedNum++) {
                const isTrulyAvailable = await this.checkBedTrulyAvailable(this.selectedRoom.dormRoomId, bedNum);
                // 床位被锁定如果它不是真正可用的
                this.bedLockStatus[bedNum] = !isTrulyAvailable;
            }
        },
        
        // 判断床位是否可用（没有被占用）
        isBedAvailable(bedNum) {
            if (!this.selectedRoom) return false;
            let bedField;
            switch(bedNum) {
                case 1:
                    bedField = 'firstBed';
                    break;
                case 2:
                    bedField = 'secondBed';
                    break;
                case 3:
                    bedField = 'thirdBed';
                    break;
                case 4:
                    bedField = 'fourthBed';
                    break;
                default:
                    return false;
            }
            // 检查对应床位字段是否为空(null或undefined)
            const isFieldEmpty = this.selectedRoom[bedField] === null || this.selectedRoom[bedField] === undefined;
            
            return isFieldEmpty;
        },
        
        // 获取床位占用状态
        getBedStatus(bedNum) {
            if (!this.selectedRoom) return 'unavailable'; // 不可用状态
            
            // 检查床位是否被占用
            let bedField;
            switch(bedNum) {
                case 1:
                    bedField = 'firstBed';
                    break;
                case 2:
                    bedField = 'secondBed';
                    break;
                case 3:
                    bedField = 'thirdBed';
                    break;
                case 4:
                    bedField = 'fourthBed';
                    break;
                default:
                    return 'unavailable';
            }
            
            const isFieldEmpty = this.selectedRoom[bedField] === null || this.selectedRoom[bedField] === undefined;
            const isOccupied = !isFieldEmpty;
            
            // 如果床位被占用，直接返回occupied状态
            if (isOccupied) {
                return 'occupied';
            }
            
            // 如果床位空闲，再检查是否被锁定
            if (this.isBedLocked(bedNum)) {
                return 'locked'; // 床位空闲但被锁定
            }
            
            // 床位空闲且未被锁定
            return 'available';
        },
        
        // 判断床位是否被锁定（在其他未处理的申请中作为目标床位）
        isBedLocked(bedNum) {
            return this.bedLockStatus[bedNum] || false;
        },
        
        // 检查床位是否真正可用（包括锁定状态）
        async checkBedTrulyAvailable(dormRoomId, bedNum) {
            try {
                const response = await request.get(`/room/checkBedTrulyAvailable/${dormRoomId}/${bedNum}`);
                return response.code === "0"; // 如果code为0，表示可用
            } catch (error) {
                return false; // 如果有错误，认为不可用
            }
        },
        
        // 选择床位
        async selectBed(bedNum) {
            const bedStatus = this.getBedStatus(bedNum);
            
            if (bedStatus === 'available') {
                // 检查床位是否真正可用（包括锁定状态）
                const isTrulyAvailable = await this.checkBedTrulyAvailable(this.selectedRoom.dormRoomId, bedNum);
                if (isTrulyAvailable) {
                    this.selectedBed = bedNum;
                    // 显示成功提示
                    ElMessage({
                        message: `已选择床位 ${bedNum}`,
                        type: "success",
                    });
                } else {
                    // 床位被锁定或已被占用
                    ElMessage({
                        message: `床位 ${bedNum} 已被锁定或已被占用，无法选择`,
                        type: "warning",
                    });
                }
            } else if (bedStatus === 'locked') {
                // 床位被锁定，不能选择
                ElMessage({
                    message: `床位 ${bedNum} 已被锁定，无法选择`,
                    type: "warning",
                });
            } else if (bedStatus === 'occupied') {
                // 床位已被占用，不能选择
                ElMessage({
                    message: `床位 ${bedNum} 已被占用，无法选择`,
                    type: "warning",
                });
            }
        },
        // 确认选择床位
        confirmBedSelection() {
            if (this.selectedBed) {
                // 确保房间号是数字类型
                this.form.towardsRoomId = Number(this.selectedRoom.dormRoomId);
                this.form.towardsBedId = this.selectedBed;
                this.bedSelectDialogVisible = false;
            }
        },
        // 处理房间选择对话框页码大小变化
        handleRoomSizeChange(pageSize) {
            this.roomPageSize = pageSize;
            this.roomPageNum = 1;
            this.loadAvailableRooms();
        },
        // 处理房间选择对话框页码变化
        handleRoomCurrentChange(pageNum) {
            this.roomPageNum = pageNum;
            this.loadAvailableRooms();
        },
        filterTag(value, row) {
            return row.gender === value;
        },
        add() {
            this.dialogVisible = true;
            this.$nextTick(() => {
                if (this.$refs.form) {
                    this.$refs.form.resetFields();
                }
                this.form.username = JSON.parse(sessionStorage.getItem("user")).username;
                this.form.name = JSON.parse(sessionStorage.getItem("user")).name;
                // 设置当前时间为申请时间
                const now = new Date();
                this.form.applyTime = now.getFullYear() + '-' + 
                    String(now.getMonth() + 1).padStart(2, '0') + '-' + 
                    String(now.getDate()).padStart(2, '0') + ' ' + 
                    String(now.getHours()).padStart(2, '0') + ':' + 
                    String(now.getMinutes()).padStart(2, '0') + ':' + 
                    String(now.getSeconds()).padStart(2, '0');
                request.get("/room/getMyRoom/" + this.form.username).then((res) => {
                    this.form.currentRoomId = res.data.dormRoomId
                    this.form.currentBedId = this.calBedNum(this.form.username, res.data)
                });
                this.judgeOption = true;
            });
        },
        calBedNum(username, data) {
            if (data.firstBed === username) {
                return 1;
            } else if (data.secondBed === username) {
                return 2;
            } else if (data.thirdBed === username) {
                return 3;
            } else if (data.fourthBed === username) {
                return 4;
            }
            // 如果找不到对应的床位，返回 null 或 0
            return 0;
        },
        judgeOrderState(state) {
            if (state === '通过') {
                this.orderState = true
            } else if (state === '驳回') {
                this.orderState = false
            } else if (state === '未处理') {
                this.orderState = false
            }
        },
        save() {
            this.$refs.form.validate(async (valid) => {
                if (valid) {
                    // 在提交前再次检查目标床位是否可用
                    if (this.form.towardsRoomId && this.form.towardsBedId) {
                        const isTrulyAvailable = await this.checkBedTrulyAvailable(this.form.towardsRoomId, this.form.towardsBedId);
                        if (!isTrulyAvailable) {
                            ElMessage({
                                message: "目标床位已被锁定或已被占用，请重新选择",
                                type: "error",
                            });
                            return;
                        }
                    }
                    
                    if (this.judgeOption === false) {
                        //修改
                        this.judgeOrderState(this.form.state)
                        request.put("/adjustRoom/update/" + this.orderState, this.form).then((res) => {
                            if (res.code === "0") {
                                ElMessage({
                                    message: "修改成功",
                                    type: "success",
                                });
                                this.search = "";
                                this.load();
                                this.checkPendingApplication(); // 更新未处理申请状态
                                this.dialogVisible = false;
                            } else if (res.msg === "重复操作") {
                                ElMessage({
                                    message: res.msg,
                                    type: "error",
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
                    } else if (this.judgeOption === true) {
                        //添加
                        request.post("/adjustRoom/add", this.form).then((res) => {
                            if (res.code === "0") {
                                ElMessage({
                                    message: "添加成功",
                                    type: "success",
                                });
                                this.search = "";
                                this.load();
                                this.checkPendingApplication(); // 更新未处理申请状态
                                this.dialogVisible = false;
                            } else {
                                ElMessage({
                                    message: res.msg,
                                    type: "error",
                                });
                            }
                        }).catch((error) => {
                            // 处理服务器返回的错误，如已有未处理申请等
                            if (error.response && error.response.data && error.response.data.msg) {
                                ElMessage({
                                    message: error.response.data.msg,
                                    type: "error",
                                });
                            } else {
                                ElMessage({
                                    message: "提交申请失败：" + (error.message || "未知错误"),
                                    type: "error",
                                });
                            }
                        });
                    }
                }
            });
        },
        cancel() {
            if (this.$refs.form) {
                this.$refs.form.resetFields();
            }
            this.dialogVisible = false;
            this.detailDialog = false;
        },
        showDetail(row) {
            // 查看详情
            this.detailDialog = true;
            this.$nextTick(() => {
                if (this.$refs.form) {
                    this.$refs.form.resetFields();
                }
                this.form = JSON.parse(JSON.stringify(row));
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
        
        // 重置搜索
        resetSearch() {
            this.search = '';
            this.currentPage = 1;
            this.load();
        },
        
        // 撤回申请
        withdrawApply(row) {
            // 确认撤回操作
            this.$confirm('确定要撤回此调宿申请吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                // 获取当前登录用户信息
                const currentUser = JSON.parse(sessionStorage.getItem("user"));
                
                // 调用撤回接口
                request.put(`/adjustRoom/withdraw/${row.id}`, {
                    username: currentUser.username
                }).then((res) => {
                    if (res.code === "0") {
                        ElMessage({
                            message: "撤回申请成功",
                            type: "success",
                        });
                        // 重新加载数据
                        this.load();
                        this.checkPendingApplication(); // 撤回后重新检查未处理申请状态
                    } else {
                        ElMessage({
                            message: res.msg,
                            type: "error",
                        });
                    }
                }).catch((error) => {
                    ElMessage({
                        message: error.response?.data?.msg || "撤回申请失败",
                        type: "error",
                    });
                });
            });
        },
        
        // 检查是否有未处理的申请
        checkPendingApplication() {
            const currentUser = JSON.parse(sessionStorage.getItem("user"));
            if (!currentUser || !currentUser.username) {
                this.hasPendingApplication = false;
                return;
            }
            
            request.get("/adjustRoom/find", {
                params: {
                    pageNum: 1,
                    pageSize: 10,
                    search: "",
                    username: currentUser.username
                },
            }).then((res) => {
                if (res.code === "0" && res.data && res.data.records) {
                    // 检查是否存在状态为"未处理"的申请
                    const pendingApplication = res.data.records.find(app => app.state === "未处理");
                    this.hasPendingApplication = !!pendingApplication;
                } else {
                    this.hasPendingApplication = false;
                }
            }).catch(() => {
                this.hasPendingApplication = false;
            });
        },
    },
}