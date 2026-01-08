import request from "@/utils/request";
import { ElMessage } from 'element-plus';
export default {
    name: "BatchLeaveRoom",
    data() {
        return {
            admissionYear: null,
            college: [],
            loading: false,
            collegeOptions: [],
        }
    },
    mounted() {
        this.loadCollegeOptions();
    },
    methods: {
        getYearOptions() {
            const currentYear = new Date().getFullYear();
            const years = [];
            // 生成从2020年到未来2年的年份选项
            for (let year = currentYear - 10; year <= currentYear + 2; year++) {
                years.push(year);
            }
            return years.reverse(); // 从新到旧排序
        },
        batchLeaveByYear() {
            if (!this.admissionYear) {
                ElMessage({
                    message: "请选择入学年份",
                    type: "warning",
                });
                return;
            }
            
            let confirmMsg = `确定要对入学年份为 ${this.admissionYear} 的学生进行批量退宿吗？`;
            if (this.college && this.college.length > 0) {
                confirmMsg = `确定要对入学年份为 ${this.admissionYear} 且属于 ${this.college.join(', ')} 学院的学生进行批量退宿吗？此操作不可撤销！`;
            } else {
                confirmMsg = `确定要对入学年份为 ${this.admissionYear} 的所有学生进行批量退宿吗？此操作不可撤销！`;
            }
            
            // 确认批量退宿操作
            this.$confirm(confirmMsg, '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                this.loading = true;
                // 构建请求URL，包含年份和学院参数
                let url = `/batchLeaveRoom/batchLeaveByYear/${this.admissionYear}`;
                if (this.college && this.college.length > 0) {
                    // 如果选择了多个学院，将它们用逗号连接
                    const collegeParam = this.college.join(',');
                    url += `?college=${encodeURIComponent(collegeParam)}`;
                }
                request.put(url).then((res) => {
                    this.loading = false;
                    if (res.code === "0") {
                        ElMessage({
                            message: `批量退宿成功，处理了 ${res.data} 名学生`,
                            type: "success",
                        });
                    } else {
                        ElMessage({
                            message: res.msg || "批量退宿失败",
                            type: "error",
                        });
                    }
                }).catch((error) => {
                    this.loading = false;
                    ElMessage({
                        message: error.response?.data?.msg || "批量退宿失败：" + error.message,
                        type: "error",
                    });
                });
            });
        },
        loadCollegeOptions() {
            request.get('/building/getColleges').then(res => {
                if (res.code === '0') {
                    this.collegeOptions = res.data.map(college => ({
                        value: college,
                        label: college
                    }));
                } else {
                    ElMessage({
                        message: res.msg || "获取学院列表失败",
                        type: "error",
                    });
                }
            }).catch(error => {
                ElMessage({
                    message: "获取学院列表失败：" + error.message,
                    type: "error",
                });
            });
        }
    }
}