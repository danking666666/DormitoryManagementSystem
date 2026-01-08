<template>
  <div class="calendar">
    <section class="header">
      {{ currentDate.year }}年{{ currentDate.month }}月{{ currentDate.day }}日
    </section>
    <ul class="week-area">
      <li v-for="(item, index) in weekArr" :key="index" class="week-item">
        <span class="week-font calendar-item">{{ item }}</span>
      </li>
    </ul>
    <section class="data-container">
      <ul class="data-area">
        <li
          v-for="(item, index) in currentMonthData"
          :key="index"
          :class="[
            'data-item',
            { selected: item.isToday },
            { 'other-item': !item.isCurrentMonth }
          ]"
          :style="`height: ${itemHeight}px`"
        >
          <span class="data-font calendar-item">{{ item.day }}</span>
        </li>
      </ul>
    </section>
  </div>
</template>

<script>
export default {
  name: "calendar",
  data() {
    return {
      weekArr: ["日", "一", "二", "三", "四", "五", "六"], // 星期数组
      currentDate: {}, // 当前日期信息
      currentMonthData: [], // 当前月份数据
      itemHeight: 50, // 子元素行高
    };
  },
  created() {
    this.initCurrentDate();
  },
  methods: {
    // 初始化当前日期
    initCurrentDate() {
      const now = new Date();
      this.currentDate = {
        year: now.getFullYear(),
        month: now.getMonth() + 1,
        day: now.getDate(),
      };
      this.currentMonthData = this.getCurrentMonthData();
    },
    // 获取当前月份数据
    getCurrentMonthData() {
      const {year, month} = this.currentDate;
      let dataArr = [];
      let daysInMonth = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31];

      if ((year % 4 === 0 && year % 100 !== 0) || year % 400 === 0) {
        daysInMonth[1] = 29;
      }

      const monthStartWeekDay = new Date(year, month - 1, 1).getDay();
      const monthEndWeekDay = new Date(year, month, 1).getDay() || 7;

      const preInfo = this.getPreMonth();
      const nextInfo = this.getNextMonth();

      // 添加上个月的日期
      for (let i = 0; i < monthStartWeekDay; i++) {
        let preObj = {
          type: "pre",
          day: daysInMonth[preInfo.month - 1] - (monthStartWeekDay - i - 1),
          month: preInfo.month,
          year: preInfo.year,
          isCurrentMonth: false,
          isToday: false,
        };
        dataArr.push(preObj);
      }

      // 添加当前月的日期
      for (let i = 0; i < daysInMonth[month - 1]; i++) {
        const day = i + 1;
        let itemObj = {
          type: "normal",
          day: day,
          month: month,
          year: year,
          isCurrentMonth: true,
          isToday: day === this.currentDate.day && 
                   month === this.currentDate.month && 
                   year === this.currentDate.year,
        };
        dataArr.push(itemObj);
      }

      // 添加下个月的日期
      for (let i = 0; i < 7 - monthEndWeekDay; i++) {
        let nextObj = {
          type: "next",
          day: i + 1,
          month: nextInfo.month,
          year: nextInfo.year,
          isCurrentMonth: false,
          isToday: false,
        };
        dataArr.push(nextObj);
      }

      return dataArr;
    },
    // 获取上个月信息
    getPreMonth() {
      let {year, month} = this.currentDate;
      if (month === 1) {
        year -= 1;
        month = 12;
      } else {
        month -= 1;
      }
      return {year, month};
    },
    // 获取下个月信息
    getNextMonth() {
      let {year, month} = this.currentDate;
      if (month === 12) {
        year += 1;
        month = 1;
      } else {
        month += 1;
      }
      return {year, month};
    },
  },
};
</script>

<style>
.calendar {
  overflow-x: hidden;
  /*width: 385px;*/
  /*height: 440px;*/
  display: inline;
  text-align: center;
}

.header {
  padding: 0 5px;
  font-size: 18px;
  font-weight: 500;
  color: #2b4450;
  line-height: 44px;
  margin: 0 calc((14.285% - 40px) / 2 + 6px);
}

.calendar-item {
  display: block;
  width: 40px;
  height: 40px;
  text-align: center;
  line-height: 40px;
}

.selected .calendar-item {
  background: #2b4450;
  border-radius: 50%;
  color: #fff;
}

.week-area {
  width: 100%;
  display: flex;
}

.week-item {
  height: 45px;
  flex: 0 0 14.285%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.week-font {
  font-size: 15px;
  color: #2b4450;
  font-weight: 500;
}

.data-container {
  overflow: hidden;
  position: relative;
}

.data-area {
  width: 100%;
  height: 100%;
  display: flex;
  flex-flow: row wrap;
}

.data-item {
  flex: 0 0 14.285%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.data-font {
  color: #2b4450;
  font-size: 18px;
  font-weight: 400;
}

.other-item .data-font {
  color: #ccc;
}

.touch-area {
  width: 100%;
  box-sizing: border-box;
  background-color: #fff;
  position: absolute;
  left: 0;
  bottom: 0;
}

.touch-container {
  width: 100%;
  box-sizing: border-box;
  border-top: 0.5px solid #eee;
  display: flex;
  align-items: center;
  justify-content: center;
}

.touch-item {
  width: 40px;
  height: 5px;
  background: #2b4450;
  border-radius: 100px;
  opacity: 0.6;
}
</style>
