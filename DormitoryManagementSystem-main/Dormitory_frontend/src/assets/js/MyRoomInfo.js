import request from "@/utils/request";

const {ElMessage} = require("element-plus");

export default {
    name: "MyRoomInfo",
    data() {
        return {
            name: "",
            form: {
                username: "",
            },
            room: {
                dormRoomId: "",
                dormBuildId: "",
                floorNum: "",
                maxCapacity: "",
                currentCapacity: "",
                firstBed: "",
                secondBed: "",
                thirdBed: "",
                fourthBed: "",
            },
        };
    },
    created() {
        this.init();
        this.getInfo();
    },
    computed: {
        roomStatus() {
            if (this.room.currentCapacity === 0) {
                return '空宿舍';
            } else if (this.room.currentCapacity < this.room.maxCapacity) {
                return '部分入住';
            } else {
                return '已满员';
            }
        },
        roomStatusType() {
            if (this.room.currentCapacity === 0) {
                return 'info';
            } else if (this.room.currentCapacity < this.room.maxCapacity) {
                return 'warning';
            } else {
                return 'danger';
            }
        }
    },
    methods: {
        init() {
            this.form = JSON.parse(sessionStorage.getItem("user"));
            this.name = this.form.username;
        },
        getInfo() {
            request.get("/room/getMyRoom/" + this.name).then((res) => {
                if (res.code === "0") {
                    this.room = res.data;
                    console.log(this.room);
                } else {
                    ElMessage({
                        message: res.msg,
                        type: "error",
                    });
                }
            });
        },
    },
};