import request from "@/utils/request";
import { ElMessage, ElMessageBox } from 'element-plus';

export default {
    name: "NewStudentAdmission",
    data() {
        return {
            loading: false,
            college: '',
            admissionYear: null,
            selectedBuilding: null,
            colleges: [],
            buildings: [], // 按学院筛选的楼栋
            allBuildings: [], // 所有楼栋
            students: [],
            selectedBuildingInfo: null,
            loadingColleges: false,
        }
    },
    created() {
        this.loadColleges();
        this.loadAllBuildings(); // 加载所有楼栋
    },
    methods: {
        // 加载所有学院列表
        loadColleges() {
            this.loadingColleges = true;
            // 获取所有学生信息，提取学院列表
            request.get("/stu/find", {
                params: {
                    pageNum: 1,
                    pageSize: 1000, // 获取足够多的学生数据
                    search: '' // 不进行搜索过滤
                }
            }).then((res) => {
                if (res.code === "0") {
                    // 提取不重复的学院列表
                    const collegeSet = new Set();
                    res.data.records.forEach(student => {
                        if (student.college) {
                            collegeSet.add(student.college);
                        }
                    });
                    this.colleges = Array.from(collegeSet);
                } else {
                    ElMessage({
                        message: "获取学院列表失败: " + res.msg,
                        type: "error",
                    });
                }
                this.loadingColleges = false;
            }).catch(() => {
                ElMessage({
                    message: "获取学院列表失败",
                    type: "error",
                });
                this.loadingColleges = false;
            });
        },
        
        // 加载所有楼栋
        loadAllBuildings() {
            request.get("/building/findAll").then((res) => {
                if (res.code === "0") {
                    this.allBuildings = res.data;
                } else {
                    ElMessage({
                        message: "获取楼栋列表失败: " + res.msg,
                        type: "error",
                    });
                }
            }).catch(() => {
                ElMessage({
                    message: "获取楼栋列表失败",
                    type: "error",
                });
            });
        },
        
        // 根据学院和入学年份加载学生
        loadStudents() {
            if (!this.college || !this.admissionYear) {
                this.students = [];
                return;
            }
            
            request.get("/stu/find", {
                params: {
                    pageNum: 1,
                    pageSize: 1000,
                    search: '' // 不进行搜索过滤
                }
            }).then((res) => {
                if (res.code === "0") {
                    // 过滤出指定学院和入学年份的学生
                    this.students = res.data.records.filter(student => 
                        student.college === this.college && student.admissionYear == this.admissionYear
                    );
                } else {
                    ElMessage({
                        message: "获取学生列表失败: " + res.msg,
                        type: "error",
                    });
                }
            }).catch(() => {
                ElMessage({
                    message: "获取学生列表失败",
                    type: "error",
                });
            });
        },
        
        // 加载楼栋详细信息
        loadBuildingInfo(buildingId) {
            const building = this.allBuildings.find(b => b.dormBuildId == buildingId);
            if (building) {
                this.selectedBuildingInfo = building;
            } else {
                this.selectedBuildingInfo = null;
            }
        },
        
        // 获取年份选项
        getYearOptions() {
            const currentYear = new Date().getFullYear();
            const years = [];
            // 生成从2020年到未来2年的年份选项
            for (let year = currentYear - 10; year <= currentYear + 2; year++) {
                years.push(year);
            }
            return years.reverse(); // 从新到旧排序
        },
        
        // 执行新生入住分配
        executeAdmission() {
            if (!this.college) {
                ElMessage({
                    message: "请选择学院",
                    type: "warning",
                });
                return;
            }
            
            if (!this.admissionYear) {
                ElMessage({
                    message: "请选择入学年份",
                    type: "warning",
                });
                return;
            }
            
            if (!this.selectedBuilding) {
                ElMessage({
                    message: "请选择楼栋",
                    type: "warning",
                });
                return;
            }
            
            if (this.students.length === 0) {
                ElMessage({
                    message: "没有找到符合条件的学生",
                    type: "warning",
                });
                return;
            }
            
            // 获取楼栋信息以验证性别匹配
            const buildingInfo = this.allBuildings.find(b => b.dormBuildId == this.selectedBuilding);
            if (!buildingInfo) {
                ElMessage({
                    message: "选择的楼栋信息不存在",
                    type: "error",
                });
                return;
            }
            
            // 确认批量入住操作
            ElMessageBox.confirm(
                `确定要为学院 ${this.college} 入学年份为 ${this.admissionYear} 的 ${this.students.length} 名学生分配到 ${buildingInfo.dormBuildName}(${buildingInfo.dormBuildDetail}) 吗？\n\n注意：系统将自动验证学生性别与楼栋性别要求是否匹配，仅对尚未分配床位的学生进行分配，此操作不可撤销！`,
                '确认操作',
                {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }
            ).then(() => {
                this.loading = true;
                
                // 调用新的API接口，传入学生列表和楼栋ID
                const studentUsernames = this.students.map(student => student.username);
                
                request.post(`/room/batchNewStudentAdmissionByBuilding`, {
                    studentUsernames: studentUsernames,
                    buildingId: this.selectedBuilding
                }).then((res) => {
                    this.loading = false;
                    if (res.code === "0") {
                        const assignedCount = res.data;
                        if (assignedCount === 0) {
                            ElMessage({
                                message: "没有学生被分配床位，可能因为性别不匹配或床位已满",
                                type: "warning",
                            });
                        } else {
                            ElMessage({
                                message: `成功为 ${assignedCount} 名学生分配了床位`,
                                type: "success",
                            });
                        }
                    } else {
                        ElMessage({
                            message: "新生入住分配失败: " + res.msg,
                            type: "error",
                        });
                    }
                }).catch(() => {
                    this.loading = false;
                    ElMessage({
                        message: "新生入住分配失败",
                        type: "error",
                    });
                });
            }).catch(() => {
                // 用户取消操作
                ElMessage({
                    type: 'info',
                    message: '操作已取消'
                });
            });
        },
    }
}